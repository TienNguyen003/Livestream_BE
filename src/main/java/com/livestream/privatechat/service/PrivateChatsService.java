package com.livestream.privatechat.service;

import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.privatechat.dto.request.PrivateChatsRequest;
import com.livestream.privatechat.dto.response.PrivateChatsResponse;
import com.livestream.privatechat.entity.PrivateChats;
import com.livestream.privatechat.mapper.PrivateChatsMapper;
import com.livestream.privatechat.repository.PrivateChatsRepository;
import com.livestream.user.entity.Users;
import com.livestream.user.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PrivateChatsService {
    PrivateChatsRepository chatRepository;
    PrivateChatsMapper chatMapper;
    UserRepository userRepository;

    public PrivateChatsResponse create(PrivateChatsRequest request) {
        PrivateChats chat = chatMapper.toPrivateChats(request);
        applyUsers(chat, request);

        if (chat.getCreatedAt() == null) {
            chat.setCreatedAt(LocalDateTime.now());
        }
        chat.setUpdatedAt(LocalDateTime.now());

        chatRepository.save(chat);
        return chatMapper.toPrivateChatsResponse(chat);
    }

    public PrivateChatsResponse getByChatId(int chatId) {
        return chatMapper.toPrivateChatsResponse(chatRepository.findById(chatId)
                .orElseThrow(() -> new AppException(ErrorCode.PRIVATE_CHAT_NOT_FOUND)));
    }

    public List<PrivateChatsResponse> get(int idUser, int status) {
        return chatRepository.findByUserId(idUser, status)
                .stream()
                .map(chatMapper::toPrivateChatsResponse)
                .toList();
    }

    public PrivateChatsResponse update(PrivateChatsRequest request, int id) {
        PrivateChats chat = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRIVATE_CHAT_NOT_FOUND));

        chatMapper.updatePrivateChats(chat, request);
        applyUsers(chat, request);
        chat.setUpdatedAt(LocalDateTime.now());

        return chatMapper.toPrivateChatsResponse(chatRepository.save(chat));
    }

    public void delete(int id) {
        PrivateChats chat = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRIVATE_CHAT_NOT_FOUND));
        chat.setStatus(0);
        chatRepository.save(chat);
    }

    private void applyUsers(PrivateChats chat, PrivateChatsRequest request) {
        if (request.getUserOneId() != null && !request.getUserOneId().isBlank()) {
            chat.setUserOneId(resolveUser(request.getUserOneId()));
        }
        if (request.getUserTwoId() != null && !request.getUserTwoId().isBlank()) {
            chat.setUserTwoId(resolveUser(request.getUserTwoId()));
        }
    }

    private Users resolveUser(String rawId) {
        try {
            int userId = Integer.parseInt(rawId.trim());
            return userRepository.findById(userId)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        } catch (NumberFormatException ex) {
            throw new AppException(ErrorCode.USER_NOT_EXISTED);
        }
    }
}
