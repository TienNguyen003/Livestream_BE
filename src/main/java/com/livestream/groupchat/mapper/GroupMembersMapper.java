package com.livestream.groupchat.mapper;

import com.livestream.groupchat.dto.request.GroupChatMemberRequest;
import com.livestream.groupchat.dto.response.GroupChatMemberResponse;
import com.livestream.groupchat.entity.GroupChatMember;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GroupMembersMapper {
    GroupChatMember toGroupChatMember(GroupChatMemberRequest request);

    GroupChatMemberResponse toGroupChatMemberResponse(GroupChatMember chat);

    void updateGroupChatMember(@MappingTarget GroupChatMember chat, GroupChatMemberRequest request);
}
