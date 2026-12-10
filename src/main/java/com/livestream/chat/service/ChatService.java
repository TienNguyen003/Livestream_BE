package com.livestream.chat.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.livestream.chat.dto.response.ChatCommentResponse;
import com.livestream.common.websocket.ChatMessage;
import com.livestream.chat.entity.ChatComment;
import com.livestream.livestream.entity.Livestream;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.chat.mapper.ChatCommentMapper;
import com.livestream.chat.repository.ChatCommentRepository;
import com.livestream.livestream.repository.LivestreamRepository;
import com.livestream.moderator.repository.ModeratorRepository;
import com.livestream.user.repository.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import com.livestream.common.websocket.LivestreamStatus;

/**
 * Realtime chat cho livestream.
 * - Ghi nhan tin nhan vao bang chat_comment
 * - Ap dung cac gioi han chat (ban / timeout / slow mode / followers-only /
 *   subscribers-only / emotes-only)
 * - Broadcast su kien CHAT / PIN / UNPIN / DELETE / SYSTEM qua STOMP
 */
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatService {

    public static final String TYPE_CHAT = "CHAT";
    public static final String TYPE_PIN = "PIN";
    public static final String TYPE_UNPIN = "UNPIN";
    public static final String TYPE_DELETE = "DELETE";
    public static final String TYPE_SYSTEM = "SYSTEM";

    ChatCommentRepository chatCommentRepository;
    LivestreamRepository livestreamRepository;
    UserRepository userRepository;
    ModeratorRepository moderatorRepository;
    ChatRestrictionService chatRestrictionService;
    ChatCommentMapper chatCommentMapper;
    SimpMessagingTemplate messagingTemplate;

    /**
     * Gui tin nhan chat (dung cho REST / WebSocket) va broadcast toi room.
     */
    @Transactional
    public ChatMessage sendMessage(int userId, int livestreamId, String content) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Livestream livestream = livestreamRepository.findById(livestreamId)
                .orElseThrow(() -> new AppException(ErrorCode.LIVESTREAM_NOT_EXISTED));

        // Kiem tra quyen gui tin nhan (nem AppException neu bi chan)
        chatRestrictionService.canSendMessage(livestreamId, userId);

        ChatComment comment = ChatComment.builder()
                .livestream(livestream)
                .user(user)
                .message(content)
                .createdAt(LocalDateTime.now())
                .isPinned(false)
                .build();

        comment = chatCommentRepository.save(comment);

        ChatMessage payload = toChatMessage(comment, TYPE_CHAT);
        broadcast(livestreamId, payload);
        return payload;
    }

    /**
     * Gui tin nhan theo username (dung cho luong WebSocket khi chua resolve duoc
     * SecurityContext).
     */
    @Transactional
    public ChatMessage sendMessageByUsername(String username, int livestreamId, String content) {
        if (username == null || username.isBlank()) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        Users user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        return sendMessage(user.getId(), livestreamId, content);
    }

    public Page<ChatCommentResponse> getMessages(int livestreamId, Pageable pageable) {
        if (!livestreamRepository.existsById(livestreamId)) {
            throw new AppException(ErrorCode.LIVESTREAM_NOT_EXISTED);
        }
        return chatCommentRepository.findByLivestreamId(livestreamId, pageable)
                .map(chatCommentMapper::toChatCommentResponse);
    }

    public List<ChatCommentResponse> getPinnedMessages(int livestreamId) {
        if (!livestreamRepository.existsById(livestreamId)) {
            throw new AppException(ErrorCode.LIVESTREAM_NOT_EXISTED);
        }
        return chatCommentRepository.findByLivestreamIdAndIsPinnedTrue(livestreamId).stream()
                .map(chatCommentMapper::toChatCommentResponse)
                .toList();
    }

    /**
     * Ghim mot tin nhan (chu kenh hoac moderator).
     */
    @Transactional
    public ChatMessage pinMessage(int userId, int commentId) {
        ChatComment comment = requireModerationRights(userId, commentId);
        comment.setPinned(true);
        comment = chatCommentRepository.save(comment);

        ChatMessage payload = toChatMessage(comment, TYPE_PIN);
        broadcast(comment.getLivestream().getId(), payload);
        return payload;
    }

    @Transactional
    public ChatMessage unpinMessage(int userId, int commentId) {
        ChatComment comment = requireModerationRights(userId, commentId);
        comment.setPinned(false);
        comment = chatCommentRepository.save(comment);

        ChatMessage payload = toChatMessage(comment, TYPE_UNPIN);
        broadcast(comment.getLivestream().getId(), payload);
        return payload;
    }

    @Transactional
    public ChatMessage deleteMessage(int userId, int commentId) {
        ChatComment comment = requireModerationRights(userId, commentId);
        int livestreamId = comment.getLivestream().getId();

        ChatMessage payload = toChatMessage(comment, TYPE_DELETE);
        chatCommentRepository.delete(comment);
        broadcast(livestreamId, payload);
        return payload;
    }

    /**
     * Broadcast tin nhan he thong (bat dau/ket thuc stream, ban, ...) toi room.
     */
    public void broadcastSystemMessage(int livestreamId, String content) {
        ChatMessage payload = ChatMessage.builder()
                .livestreamId(livestreamId)
                .message(content)
                .type(TYPE_SYSTEM)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .build();
        broadcast(livestreamId, payload);
    }

    public void broadcastLivestreamStatus(com.livestream.common.websocket.LivestreamStatus status) {
        messagingTemplate.convertAndSend("/receive/livestream/status", status);
    }

    public void broadcastViewerCount(int livestreamId, int viewersCount) {
        messagingTemplate.convertAndSend(
                "/receive/livestream/" + livestreamId + "/viewers",
                viewersCount);
    }

    private void broadcast(int livestreamId, ChatMessage payload) {
        messagingTemplate.convertAndSend("/receive/chat/" + livestreamId, payload);
    }

    /**
     * Kiem tra user hien tai co quyen xoa/ghim tin nhan trong livestream khong.
     */
    private ChatComment requireModerationRights(int userId, int commentId) {
        ChatComment comment = chatCommentRepository.findById(commentId)
                .orElseThrow(() -> new AppException(ErrorCode.CHAT_COMMENT_NOT_EXISTED));

        int channelId = comment.getLivestream().getChannel().getId();
        int ownerId = comment.getLivestream().getChannel().getUser().getId();

        if (userId != ownerId && !moderatorRepository.existsByUserIdAndChannelId(userId, channelId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return comment;
    }

    private ChatMessage toChatMessage(ChatComment comment, String type) {
        Users user = comment.getUser();
        Livestream livestream = comment.getLivestream();
        return ChatMessage.builder()
                .id(comment.getId())
                .userId(user != null ? user.getId() : 0)
                .username(user != null ? user.getUsername() : null)
                .avatar(user != null ? user.getUrlImage() : null)
                .message(comment.getMessage())
                .livestreamId(livestream != null ? livestream.getId() : 0)
                .isPinned(comment.isPinned())
                .type(type)
                .timestamp(comment.getCreatedAt() != null
                        ? comment.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                        : LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .build();
    }

    public static String currentUsername() {
        var context = SecurityContextHolder.getContext();
        if (context == null || context.getAuthentication() == null) {
            return null;
        }
        return context.getAuthentication().getName();
    }
}
