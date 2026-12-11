package com.livestream.groupchat.service;

import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.groupchat.dto.request.GroupChatMemberRequest;
import com.livestream.groupchat.dto.response.GroupChatMemberResponse;
import com.livestream.groupchat.entity.GroupChatMember;
import com.livestream.groupchat.mapper.GroupMembersMapper;
import com.livestream.groupchat.repository.GroupMembersRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GroupMembersService {
    GroupMembersRepository memberRepository;
    GroupMembersMapper memberMapper;

    public GroupChatMemberResponse create(GroupChatMemberRequest request) {
        GroupChatMember chat = memberMapper.toGroupChatMember(request);
        memberRepository.save(chat);
        return memberMapper.toGroupChatMemberResponse(chat);
    }

    public List<GroupChatMemberResponse> getAll() {
        return memberRepository.findAll().stream().map(memberMapper::toGroupChatMemberResponse).toList();
    }

    public GroupChatMemberResponse get(int id) {
        return memberMapper.toGroupChatMemberResponse(memberRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.GROUP_MEMBER_NOT_FOUND)));
    }

    public GroupChatMemberResponse update(GroupChatMemberRequest request, int id) {
        GroupChatMember chat = memberRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.GROUP_MEMBER_NOT_FOUND));

        memberMapper.updateGroupChatMember(chat, request);
        return memberMapper.toGroupChatMemberResponse(memberRepository.save(chat));
    }

    public void delete(int id) {
        memberRepository.deleteById(id);
    }
}
