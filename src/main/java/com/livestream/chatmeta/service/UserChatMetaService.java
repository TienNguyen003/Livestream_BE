package com.livestream.chatmeta.service;

import com.livestream.chatmeta.dto.request.UserChatMetaRequest;
import com.livestream.chatmeta.dto.response.UserChatMetaResponse;
import com.livestream.chatmeta.entity.UserChatMeta;
import com.livestream.chatmeta.mapper.UserChatMetaMapper;
import com.livestream.chatmeta.repository.UserChatMetaRepository;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserChatMetaService {
    UserChatMetaRepository metaRepository;
    UserChatMetaMapper metaMapper;

    public UserChatMetaResponse create(UserChatMetaRequest request) {
        UserChatMeta chatMeta = request.getChatType() != null
                ? metaRepository.findByChatIdAndUserIdAndChatType(request.getChatId(), request.getUserId(), request.getChatType())
                : metaRepository.findByChatIdAndUserId(request.getChatId(), request.getUserId());

        boolean hasLastSeenAt = request.getLastSeenAt() != null;
        boolean hasLastTimeMessage = request.getLastTimeMessage() != null;
        boolean isSeenEvent = hasLastSeenAt && !hasLastTimeMessage;
        boolean isMessageEvent = hasLastTimeMessage && (!hasLastSeenAt || request.getLastSeenAt().equals(request.getLastTimeMessage()));
        // Explicit seen update (e.g. sender marks chat as read) should win over "same timestamp" heuristic.
        if (hasLastSeenAt && hasLastTimeMessage && request.getUnreadCount() != null && request.getUnreadCount() == 0) {
            isSeenEvent = true;
            isMessageEvent = false;
        }

        if (chatMeta == null) {
            chatMeta = metaMapper.toUserChatMeta(request);
            if (request.getUnreadCount() == null) {
                chatMeta.setUnreadCount(isMessageEvent ? 1 : 0);
            }
            if (isMessageEvent) {
                if (request.getLastSeenAt() != null && request.getLastSeenAt().equals(request.getLastTimeMessage())) {
                    chatMeta.setLastSeenAt(null);
                }
            }
        } else {
            if (isSeenEvent) {
                chatMeta.setLastSeenAt(request.getLastSeenAt());
                chatMeta.setUnreadCount(request.getUnreadCount() != null ? request.getUnreadCount() : 0);
            } else if (isMessageEvent) {
                chatMeta.setLastTimeMessage(request.getLastTimeMessage());
                chatMeta.setUnreadCount(chatMeta.getUnreadCount() + 1);
            } else if (hasLastSeenAt) {
                chatMeta.setLastSeenAt(request.getLastSeenAt());
                if (request.getUnreadCount() != null) {
                    chatMeta.setUnreadCount(request.getUnreadCount());
                }
            }
            if (request.getChatType() != null) {
                chatMeta.setChatType(request.getChatType());
            }
        }

        metaRepository.save(chatMeta);
        return metaMapper.toUserChatMetaResponse(chatMeta);
    }

    public List<UserChatMetaResponse> getAll() {
        return metaRepository.findAll().stream().map(metaMapper::toUserChatMetaResponse).toList();
    }

    public List<UserChatMetaResponse> get(Long chatId, String userId, Integer chatType) {
        return metaRepository.findByChatId(chatId, userId, chatType).stream().map(metaMapper::toUserChatMetaResponse).toList();
    }

    public UserChatMetaResponse update(UserChatMetaRequest request, int id) {
        UserChatMeta meta = metaRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CHAT_META_NOT_FOUND));

        metaMapper.updateUserChatMeta(meta, request);

        return metaMapper.toUserChatMetaResponse(metaRepository.save(meta));
    }

    public void delete(int id) {
        metaRepository.deleteById(id);
    }
}
