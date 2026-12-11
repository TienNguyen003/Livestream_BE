package com.livestream.chatfile.mapper;

import com.livestream.chatfile.dto.request.ChatFilesRequest;
import com.livestream.chatfile.dto.response.ChatFilesResponse;
import com.livestream.chatfile.entity.ChatFiles;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ChatFilesMapper {
    ChatFiles toChatFiles(ChatFilesRequest request);

    ChatFilesResponse toChatFilesResponse(ChatFiles files);

    void updateChatFiles(@MappingTarget ChatFiles files, ChatFilesRequest request);
}
