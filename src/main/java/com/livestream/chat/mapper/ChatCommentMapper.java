package com.livestream.chat.mapper;

import com.livestream.chat.dto.request.ChatMessageRequest;
import com.livestream.chat.dto.response.ChatCommentResponse;
import com.livestream.chat.entity.ChatComment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ChatCommentMapper {
    ChatComment toChatComment(ChatMessageRequest request);

    ChatCommentResponse toChatCommentResponse(ChatComment chatComment);
}
