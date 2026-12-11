package com.livestream.privatechat.service;

import com.livestream.chatmessage.dto.response.ChatMessagesResponse;
import com.livestream.chatmessage.entity.ChatMessages;
import com.livestream.chatmessage.mapper.ChatMessagesMapper;
import com.livestream.chatmessage.repository.ChatMessagesRepository;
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
    ChatMessagesRepository chatMessagesRepository;
    ChatMessagesMapper chatMessagesMapper;

    public PrivateChatsResponse create(PrivateChatsRequest request) {
        Users userOne = resolveUser(request.getUserOneId());
        Users userTwo = resolveUser(request.getUserTwoId());

        if (userOne.getId() == userTwo.getId()) {
            throw new AppException(ErrorCode.PRIVATE_CHAT_SELF);
        }

        PrivateChats existing = chatRepository.findExistingChat(userOne.getId(), userTwo.getId()).orElse(null);
        if (existing != null) {
            // Idempotent: return existing chat between the same two users.
            if (existing.getStatus() == 0) {
                existing.setStatus(request.getStatus() != null ? request.getStatus() : 1);
                existing.setUpdatedAt(LocalDateTime.now());
                chatRepository.save(existing);
            }
            return toResponse(existing);
        }

        PrivateChats chat = chatMapper.toPrivateChats(request);
        chat.setUserOneId(userOne);
        chat.setUserTwoId(userTwo);
        chat.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        chat.setIsPinned(request.getIsPinned() != null ? request.getIsPinned() : 0);

        if (chat.getCreatedAt() == null) {
            chat.setCreatedAt(LocalDateTime.now());
        }
        chat.setUpdatedAt(LocalDateTime.now());

        chatRepository.save(chat);
        return toResponse(chat);
    }

    public PrivateChatsResponse getByChatId(int chatId) {
        PrivateChats chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new AppException(ErrorCode.PRIVATE_CHAT_NOT_FOUND));
        return toResponse(chat);
    }

    public List<PrivateChatsResponse> get(int idUser, Integer status) {
        return chatRepository.findByUserId(idUser, status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public PrivateChatsResponse update(PrivateChatsRequest request, int id) {
        PrivateChats chat = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRIVATE_CHAT_NOT_FOUND));

        chatMapper.updatePrivateChats(chat, request);
        applyUsers(chat, request);
        chat.setUpdatedAt(LocalDateTime.now());

        return toResponse(chatRepository.save(chat));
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

    private PrivateChatsResponse toResponse(PrivateChats chat) {
        PrivateChatsResponse response = chatMapper.toPrivateChatsResponse(chat);
        ChatMessages last = chatMessagesRepository
                .findTopByChatIdAndChatTypeAndStatusOrderBySentAtDesc(chat.getId(), 0, 1)
                .orElse(null);
        if (last != null) {
            ChatMessagesResponse lastMessage = chatMessagesMapper.toChatMessagesResponse(last);
            if (last.getSenderId() != null && !last.getSenderId().isBlank()) {
                try {
                    int senderId = Integer.parseInt(last.getSenderId().trim());
                    userRepository.findById(senderId).ifPresent(lastMessage::setSender);
                } catch (NumberFormatException ignored) {
                }
            }
            response.setLastMessage(lastMessage);
        }
        return response;
    }
}
