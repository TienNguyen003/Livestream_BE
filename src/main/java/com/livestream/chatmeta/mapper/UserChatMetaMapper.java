package com.livestream.chatmeta.mapper;

import com.livestream.chatmeta.dto.request.UserChatMetaRequest;
import com.livestream.chatmeta.dto.response.UserChatMetaResponse;
import com.livestream.chatmeta.entity.UserChatMeta;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserChatMetaMapper {
    UserChatMeta toUserChatMeta(UserChatMetaRequest request);

    UserChatMetaResponse toUserChatMetaResponse(UserChatMeta chat);

    void updateUserChatMeta(@MappingTarget UserChatMeta chat, UserChatMetaRequest request);
}
