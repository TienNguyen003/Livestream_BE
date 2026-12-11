package com.livestream.messageread.service;

import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.messageread.dto.request.MessagesReadRequest;
import com.livestream.messageread.dto.response.MessagesReadResponse;
import com.livestream.messageread.entity.MessagesRead;
import com.livestream.messageread.mapper.MessagesReadMapper;
import com.livestream.messageread.repository.MessagesReadRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MessagesReadService {
    MessagesReadRepository readRepository;
    MessagesReadMapper chatMapper;

    public MessagesReadResponse create(MessagesReadRequest request) {
        MessagesRead chat = chatMapper.toMessagesRead(request);
        readRepository.save(chat);
        return chatMapper.toMessagesReadResponse(chat);
    }

    public List<MessagesReadResponse> getAll() {
        return readRepository.findAll().stream().map(chatMapper::toMessagesReadResponse).toList();
    }

    public List<MessagesRead> getBy(long chatId, int chatType, String userId) {
        return readRepository.findByChatIdAndChatTypeAndUserId(chatId, chatType, userId);
    }

    public MessagesReadResponse update(MessagesReadRequest request, int id) {
        MessagesRead chat = readRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CHAT_MESSAGE_NOT_FOUND));

        chatMapper.updateMessagesRead(chat, request);
        return chatMapper.toMessagesReadResponse(readRepository.save(chat));
    }

    public void delete(int id) {
        readRepository.deleteById(id);
    }

    public String updateRead(long chatId, int chatType, String userId) {
        List<MessagesRead> messagesRead = getBy(chatId, chatType, userId);

        for (MessagesRead message : messagesRead) {
            if (message.getIsRead() == 0 || message.getIsRead() == 1) {
                message.setIsRead(2);
                message.setRead_at(LocalDateTime.now());
            }
        }

        readRepository.saveAll(messagesRead);
        return "Update success";
    }
}
