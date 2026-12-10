package com.livestream.common.websocket;

import com.livestream.chat.service.ChatService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.livestream.common.exception.AppException;
import com.livestream.livestream.repository.LivestreamRepository;
import com.livestream.user.repository.UserRepository;

@Controller
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WebSocketController {
    SimpMessagingTemplate messagingTemplate;
    com.livestream.chat.service.ChatService chatService;
    com.livestream.user.repository.UserRepository userRepository;
    com.livestream.livestream.repository.LivestreamRepository livestreamRepository;

    /**
     * Nhan tin nhan chat tu client, luu vao DB va broadcast lai cho ca room.
     * Destination gui: /send/chat/{livestreamId}
     */
    @MessageMapping("/chat/{livestreamId}")
    public void sendChatMessage(@DestinationVariable int livestreamId, ChatMessage message) {
        String username = resolveUsername(message);
        try {
            chatService.sendMessageByUsername(username, livestreamId, message.getMessage());
        } catch (com.livestream.common.exception.AppException ex) {
            // Gui loi rieng cho nguoi gui, khong broadcast
            ChatMessage error = ChatMessage.builder()
                    .livestreamId(livestreamId)
                    .type("ERROR")
                    .message(ex.getErrorCode() != null ? ex.getErrorCode().getMessage() : "Khong the gui tin nhan")
                    .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .build();
            if (username != null) {
                messagingTemplate.convertAndSendToUser(username, "/receive/chat/errors", error);
            }
        }
    }

    /**
     * Ghim / bo ghim / xoa tin nhan qua WebSocket.
     * Message type: PIN | UNPIN | DELETE, id = chat comment id.
     */
    @MessageMapping("/chat/{livestreamId}/moderate")
    public void moderateChatMessage(@DestinationVariable int livestreamId, ChatMessage message) {
        String username = resolveUsername(message);
        if (username == null) {
            return;
        }
        Integer userId = userRepository.findByUsername(username).map(u -> u.getId()).orElse(null);
        if (userId == null) {
            return;
        }
        try {
            if (ChatService.TYPE_PIN.equalsIgnoreCase(message.getType())) {
                chatService.pinMessage(userId, message.getId());
            } else if (ChatService.TYPE_UNPIN.equalsIgnoreCase(message.getType())) {
                chatService.unpinMessage(userId, message.getId());
            } else if (ChatService.TYPE_DELETE.equalsIgnoreCase(message.getType())) {
                chatService.deleteMessage(userId, message.getId());
            }
        } catch (com.livestream.common.exception.AppException ex) {
            ChatMessage error = ChatMessage.builder()
                    .livestreamId(livestreamId)
                    .id(message.getId())
                    .type("ERROR")
                    .message(ex.getErrorCode() != null ? ex.getErrorCode().getMessage() : "Khong co quyen")
                    .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .build();
            messagingTemplate.convertAndSendToUser(username, "/receive/chat/errors", error);
        }
    }

    @MessageMapping("/reaction/{livestreamId}")
    @SendTo("/receive/reaction/{livestreamId}")
    public ReactionMessage sendReaction(@DestinationVariable int livestreamId, ReactionMessage reaction) {
        reaction.setLivestreamId(livestreamId);
        if (reaction.getUsername() == null) {
            reaction.setUsername(resolveUsername(null));
        }
        reaction.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return reaction;
    }

    // Method to broadcast livestream status updates
    public void broadcastLivestreamStatus(LivestreamStatus status) {
        messagingTemplate.convertAndSend("/receive/livestream/status", status);
    }

    // Method to update viewer count
    public void updateViewerCount(int livestreamId, int viewersCount) {
        messagingTemplate.convertAndSend(
                "/receive/livestream/" + livestreamId + "/viewers",
                viewersCount);
    }

    /**
     * Cho phep viewer tham gia room: tang viewersCount va broadcast.
     */
    @MessageMapping("/livestream/{livestreamId}/join")
    public void joinLivestream(@DestinationVariable int livestreamId) {
        livestreamRepository.findById(livestreamId).ifPresent(livestream -> {
            int viewers = livestream.getViewersCount() + 1;
            livestream.setViewersCount(viewers);
            livestreamRepository.save(livestream);
            updateViewerCount(livestreamId, viewers);
        });
    }

    @MessageMapping("/livestream/{livestreamId}/leave")
    public void leaveLivestream(@DestinationVariable int livestreamId) {
        livestreamRepository.findById(livestreamId).ifPresent(livestream -> {
            int viewers = Math.max(0, livestream.getViewersCount() - 1);
            livestream.setViewersCount(viewers);
            livestreamRepository.save(livestream);
            updateViewerCount(livestreamId, viewers);
        });
    }

    private String resolveUsername(ChatMessage message) {
        if (message != null && message.getUsername() != null && !message.getUsername().isBlank()) {
            return message.getUsername();
        }
        return ChatService.currentUsername();
    }
}

