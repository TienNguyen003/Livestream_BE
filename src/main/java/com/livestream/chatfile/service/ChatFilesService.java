package com.livestream.chatfile.service;

import com.livestream.chatfile.dto.request.ChatFilesRequest;
import com.livestream.chatfile.dto.response.ChatFilesResponse;
import com.livestream.chatfile.entity.ChatFiles;
import com.livestream.chatfile.mapper.ChatFilesMapper;
import com.livestream.chatfile.repository.ChatFilesRepository;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatFilesService {
    ChatFilesRepository chatRepository;
    ChatFilesMapper chatMapper;

    public ChatFilesResponse create(ChatFilesRequest request) {
        ChatFiles chat = chatMapper.toChatFiles(request);
        if (chat.getUploadedAt() == null) {
            chat.setUploadedAt(LocalDateTime.now());
        }
        if (request.getStatus() == null) {
            chat.setStatus(1);
        }
        chatRepository.save(chat);
        return chatMapper.toChatFilesResponse(chat);
    }

    public List<ChatFilesResponse> getAll(int status) {
        return chatRepository.findByStt(status).stream().map(chatMapper::toChatFilesResponse).toList();
    }

    public List<ChatFilesResponse> get(long chatId, int status) {
        return chatRepository.findByChatId(chatId, status).stream().map(chatMapper::toChatFilesResponse).toList();
    }

    public ChatFilesResponse update(ChatFilesRequest request, int id) {
        ChatFiles chat = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CHAT_MESSAGE_NOT_FOUND));

        chatMapper.updateChatFiles(chat, request);
        return chatMapper.toChatFilesResponse(chatRepository.save(chat));
    }

    public void delete(int id) {
        ChatFiles chat = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CHAT_MESSAGE_NOT_FOUND));
        chat.setStatus(0);
        chatRepository.save(chat);
    }
}
