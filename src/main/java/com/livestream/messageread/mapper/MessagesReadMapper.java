package com.livestream.messageread.mapper;

import com.livestream.messageread.dto.request.MessagesReadRequest;
import com.livestream.messageread.dto.response.MessagesReadResponse;
import com.livestream.messageread.entity.MessagesRead;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MessagesReadMapper {
    MessagesRead toMessagesRead(MessagesReadRequest request);

    MessagesReadResponse toMessagesReadResponse(MessagesRead chat);

    void updateMessagesRead(@MappingTarget MessagesRead chat, MessagesReadRequest request);
}
