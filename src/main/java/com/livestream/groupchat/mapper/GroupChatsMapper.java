package com.livestream.groupchat.mapper;

import com.livestream.groupchat.dto.request.GroupChatsRequest;
import com.livestream.groupchat.dto.response.GroupChatsResponse;
import com.livestream.groupchat.entity.GroupChats;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GroupChatsMapper {
    @Mapping(target = "groupName", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    GroupChats toGroupChats(GroupChatsRequest request);

    @Mapping(target = "name", source = "groupName")
    @Mapping(target = "members", ignore = true)
    @Mapping(target = "memberCount", ignore = true)
    @Mapping(target = "lastMessage", ignore = true)
    GroupChatsResponse toGroupChatsResponse(GroupChats chat);

    @Mapping(target = "groupName", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    void updateGroupChats(@MappingTarget GroupChats chat, GroupChatsRequest request);
}
