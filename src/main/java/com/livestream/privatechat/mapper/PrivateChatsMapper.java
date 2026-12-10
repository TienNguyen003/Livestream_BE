package com.livestream.privatechat.mapper;

import com.livestream.privatechat.dto.request.PrivateChatsRequest;
import com.livestream.privatechat.dto.response.PrivateChatsResponse;
import com.livestream.privatechat.entity.PrivateChats;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PrivateChatsMapper {
    @Mapping(target = "userOneId", ignore = true)
    @Mapping(target = "userTwoId", ignore = true)
    PrivateChats toPrivateChats(PrivateChatsRequest request);

    PrivateChatsResponse toPrivateChatsResponse(PrivateChats chat);

    @Mapping(target = "userOneId", ignore = true)
    @Mapping(target = "userTwoId", ignore = true)
    void updatePrivateChats(@MappingTarget PrivateChats chat, PrivateChatsRequest request);
}
