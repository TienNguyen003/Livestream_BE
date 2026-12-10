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
        UserChatMeta chatMeta = metaRepository.findByChatIdAndUserId(request.getChatId(), request.getUserId());

        if (chatMeta == null) {
            chatMeta = metaMapper.toUserChatMeta(request);
        } else {
            if (request.getLastSeenAt() != null) {
                chatMeta.setLastSeenAt(request.getLastSeenAt());
            } else {
                chatMeta.setLastTimeMessage(request.getLastTimeMessage());
                chatMeta.setUnreadCount(chatMeta.getUnreadCount() + 1);
            }
        }

        metaRepository.save(chatMeta);
        return metaMapper.toUserChatMetaResponse(chatMeta);
    }

    public List<UserChatMetaResponse> getAll() {
        return metaRepository.findAll().stream().map(metaMapper::toUserChatMetaResponse).toList();
    }

    public List<UserChatMetaResponse> get(long chatId, String userId, int chatType) {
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
