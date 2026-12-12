package com.livestream.chatmessage.service;

import com.livestream.chatmessage.dto.request.ChatMessagesRequest;
import com.livestream.chatmessage.dto.response.ChatMessagesResponse;
import com.livestream.chatmessage.entity.ChatMessages;
import com.livestream.chatmessage.mapper.ChatMessagesMapper;
import com.livestream.chatmessage.repository.ChatMessagesRepository;
import com.livestream.chatmeta.dto.request.UserChatMetaRequest;
import com.livestream.chatmeta.service.UserChatMetaService;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.groupchat.entity.GroupChatMember;
import com.livestream.groupchat.repository.GroupMembersRepository;
import com.livestream.messageread.dto.request.MessagesReadRequest;
import com.livestream.messageread.service.MessagesReadService;
import com.livestream.privatechat.dto.response.PrivateChatsResponse;
import com.livestream.privatechat.service.PrivateChatsService;
import com.livestream.user.entity.Users;
import com.livestream.user.repository.UserRepository;
import com.livestream.usersession.entity.UserSession;
import com.livestream.usersession.repository.UserSessionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatMessagesService {
    ChatMessagesRepository chatRepository;
    UserSessionRepository userSessionRepository;
    PrivateChatsService privateChatsService;
    MessagesReadService messagesReadService;
    ChatMessagesMapper chatMapper;
    UserRepository userRepository;
    UserChatMetaService userChatMetaService;
    GroupMembersRepository groupMembersRepository;

    public ChatMessagesResponse create(ChatMessagesRequest request) {
        ChatMessages chat = chatMapper.toChatMessages(request);
        if (chat.getSentAt() == null) {
            chat.setSentAt(LocalDateTime.now());
        }
        if (chat.getUpdatedAt() == null) {
            chat.setUpdatedAt(LocalDateTime.now());
        }
        if (request.getStatus() == null) {
            chat.setStatus(1);
        }

        chatRepository.save(chat);

        int chatType = request.getChatType() != null ? request.getChatType() : 0;
        String senderId = request.getSenderId() != null ? String.valueOf(request.getSenderId()) : null;
        LocalDateTime now = LocalDateTime.now();

        if (chatType == 0) {
            PrivateChatsResponse privateChats = privateChatsService.getByChatId((int) request.getChatId());

            String userTwoId = privateChats.getUserTwoId() != null ? String.valueOf(privateChats.getUserTwoId().getId()) : null;
            String userOneId = privateChats.getUserOneId() != null ? String.valueOf(privateChats.getUserOneId().getId()) : null;
            String receiverId = senderId != null && senderId.equals(userTwoId) ? userOneId : userTwoId;

            boolean isReceiverOnline = false;
            if (receiverId != null) {
                UserSession session = userSessionRepository.findByUserId(receiverId);
                isReceiverOnline = session != null && session.getIsLoggedIn() == 1;
            }

            MessagesReadRequest messagesRead = new MessagesReadRequest();
            messagesRead.setChatId(chat.getChatId());
            messagesRead.setChatType(0);
            messagesRead.setIsRead(isReceiverOnline ? 1 : 0);
            messagesRead.setRead_at(now);
            messagesRead.setUserId(receiverId);
            messagesRead.setMessageId(chat.getId());
            messagesReadService.create(messagesRead);

            updateChatMetaForMessage(chat.getChatId(), 0, senderId, receiverId != null ? List.of(receiverId) : List.of(), now);
        } else {
            List<GroupChatMember> members = groupMembersRepository.findByGroupChatId((int) request.getChatId());
            List<String> receiverIds = members.stream()
                    .map(m -> String.valueOf(m.getUserId()))
                    .filter(id -> senderId == null || !id.equals(senderId))
                    .toList();
            updateChatMetaForMessage(chat.getChatId(), chatType, senderId, receiverIds, now);
        }

        return toResponse(chat);
    }

    public List<ChatMessagesResponse> getAll(int status) {
        return chatRepository.findByStt(status).stream().map(this::toResponse).toList();
    }

    public List<ChatMessagesResponse> get(String status, long chatId) {
        return get(status, chatId, null);
    }

    public List<ChatMessagesResponse> get(String status, long chatId, Integer chatType) {
        Integer statusInt = null;
        if (status != null && !status.isBlank() && !"undefined".equalsIgnoreCase(status) && !"null".equalsIgnoreCase(status)) {
            try {
                statusInt = Integer.parseInt(status.trim());
            } catch (NumberFormatException ignored) {
                statusInt = null;
            }
        }
        return chatRepository.findByChatIdAndStatus(chatId, statusInt, chatType)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ChatMessagesResponse> getPinned(long chatId, Integer chatType) {
        return chatRepository.findPinned(chatId, chatType).stream().map(this::toResponse).toList();
    }

    public List<ChatMessagesResponse> search(long chatId, Integer chatType, String q) {
        if (q == null || q.isBlank()) return List.of();
        return chatRepository.searchByKeyword(chatId, chatType, q.trim()).stream().map(this::toResponse).toList();
    }

    public String updatePinned(long chatId, int status, int id, int type) {
        int count = chatRepository.countMessageIsPin(chatId, status, type);
        if (count == 3 && type != 0) {
            return "Chỉ được ghim tối đa 3 tin nhắn";
        }
        ChatMessages chatMessages = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CHAT_MESSAGE_NOT_FOUND));
        chatMessages.setIsPined(type);
        chatRepository.save(chatMessages);
        return "Success";
    }

    public ChatMessagesResponse update(String messageText, int id) {
        ChatMessages chat = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CHAT_MESSAGE_NOT_FOUND));

        chat.setMessageText(messageText);
        chat.setStatus(2);
        chat.setUpdatedAt(LocalDateTime.now());

        return toResponse(chatRepository.save(chat));
    }

    public void delete(int id) {
        ChatMessages chat = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CHAT_MESSAGE_NOT_FOUND));
        chat.setStatus(0);
        chatRepository.save(chat);
    }

    private ChatMessagesResponse toResponse(ChatMessages chat) {
        ChatMessagesResponse response = chatMapper.toChatMessagesResponse(chat);
        if (chat.getSenderId() != null && !chat.getSenderId().isBlank()) {
            try {
                int senderId = Integer.parseInt(chat.getSenderId().trim());
                Users sender = userRepository.findById(senderId).orElse(null);
                response.setSender(sender);
            } catch (NumberFormatException ignored) {
                // senderId is not numeric; leave sender null
            }
        }
        return response;
    }

    private void updateChatMetaForMessage(long chatId, int chatType, String senderId, List<String> receiverIds, LocalDateTime time) {
        if (senderId != null && !senderId.isBlank()) {
            userChatMetaService.create(UserChatMetaRequest.builder()
                    .chatId(chatId)
                    .userId(senderId)
                    .chatType(chatType)
                    .lastSeenAt(time)
                    .lastTimeMessage(time)
                    .unreadCount(null)
                    .build());
        }

        for (String receiverId : receiverIds) {
            if (receiverId == null || receiverId.isBlank()) continue;
            userChatMetaService.create(UserChatMetaRequest.builder()
                    .chatId(chatId)
                    .userId(receiverId)
                    .chatType(chatType)
                    .lastTimeMessage(time)
                    .build());
        }
    }
}
