package com.livestream.chatmessage.mapper;

import com.livestream.chatmessage.dto.request.ChatMessagesRequest;
import com.livestream.chatmessage.dto.response.ChatMessagesResponse;
import com.livestream.chatmessage.entity.ChatMessages;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ChatMessagesMapper {
    ChatMessages toChatMessages(ChatMessagesRequest request);

    ChatMessagesResponse toChatMessagesResponse(ChatMessages chat);

    void updateChatMessages(@MappingTarget ChatMessages chat, ChatMessagesRequest request);
}
