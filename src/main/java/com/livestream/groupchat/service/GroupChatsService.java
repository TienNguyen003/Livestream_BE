package com.livestream.groupchat.service;

import com.livestream.call.entity.CallHistory;
import com.livestream.call.repository.CallHistoryRepository;
import com.livestream.chatmessage.dto.response.ChatMessagesResponse;
import com.livestream.chatmessage.entity.ChatMessages;
import com.livestream.chatmessage.mapper.ChatMessagesMapper;
import com.livestream.chatmessage.repository.ChatMessagesRepository;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.groupchat.dto.request.GroupChatsRequest;
import com.livestream.groupchat.dto.response.GroupChatsResponse;
import com.livestream.groupchat.entity.GroupChatMember;
import com.livestream.groupchat.entity.GroupChats;
import com.livestream.groupchat.mapper.GroupChatsMapper;
import com.livestream.groupchat.repository.GroupChatsRepository;
import com.livestream.groupchat.repository.GroupMembersRepository;
import com.livestream.user.entity.Users;
import com.livestream.user.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GroupChatsService {
    GroupChatsRepository chatRepository;
    GroupMembersRepository memberRepository;
    GroupChatsMapper chatMapper;
    UserRepository userRepository;
    ChatMessagesRepository chatMessagesRepository;
    ChatMessagesMapper chatMessagesMapper;
    CallHistoryRepository callHistoryRepository;

    public GroupChatsResponse create(GroupChatsRequest request) {
        String name = resolveName(request);
        if (name == null || name.isBlank()) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }

        Integer ownerId = parseInt(request.getOwnerId());
        List<Integer> memberIds = resolveMemberIds(request, ownerId);
        if (memberIds.isEmpty()) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
        if (ownerId != null && !memberIds.contains(ownerId)) {
            memberIds.add(0, ownerId);
        }

        GroupChats chat = chatMapper.toGroupChats(request);
        chat.setGroupName(name.trim());
        chat.setOwnerId(ownerId);
        if (request.getUrlImage() != null) {
            chat.setUrlImage(request.getUrlImage());
        }
        if (chat.getCreatedAt() == null) {
            chat.setCreatedAt(LocalDateTime.now());
        }
        chat.setUpdatedAt(LocalDateTime.now());
        chat.setStatus(request.getStatus() != null ? request.getStatus() : 1);

        chatRepository.save(chat);

        for (Integer memberId : memberIds) {
            GroupChatMember member = GroupChatMember.builder()
                    .groupChatId(chat.getId())
                    .userId(memberId)
                    .build();
            memberRepository.save(member);
        }

        return toDetailResponse(chat);
    }

    public List<GroupChatsResponse> getAll(int status) {
        return chatRepository.findByStt(status).stream().map(this::toListResponse).toList();
    }

    public GroupChatsResponse get(int id) {
        GroupChats chat = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.GROUP_CHAT_NOT_FOUND));
        return toDetailResponse(chat);
    }

    public List<GroupChatsResponse> getByUserId(int userId) {
        List<GroupChatMember> memberships = memberRepository.findByUserId(userId);
        List<GroupChatsResponse> result = new ArrayList<>();
        for (GroupChatMember membership : memberships) {
            chatRepository.findById(membership.getGroupChatId()).ifPresent(chat -> {
                if (chat.getStatus() == 1) {
                    result.add(toListResponse(chat));
                }
            });
        }
        return result;
    }

    public GroupChatsResponse update(GroupChatsRequest request, int id) {
        GroupChats chat = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.GROUP_CHAT_NOT_FOUND));

        String name = resolveName(request);
        if (name != null && !name.isBlank()) {
            chat.setGroupName(name.trim());
        }
        if (request.getUrlImage() != null) {
            chat.setUrlImage(request.getUrlImage());
        }
        Integer ownerId = parseInt(request.getOwnerId());
        if (ownerId != null) {
            chat.setOwnerId(ownerId);
        }
        chat.setUpdatedAt(LocalDateTime.now());
        chatRepository.save(chat);

        List<Integer> memberIds = resolveMemberIds(request, ownerId);
        if (!memberIds.isEmpty()) {
            // Replace members if provided
            List<GroupChatMember> existing = memberRepository.findByGroupChatId(chat.getId());
            memberRepository.deleteAll(existing);
            for (Integer memberId : memberIds) {
                memberRepository.save(GroupChatMember.builder()
                        .groupChatId(chat.getId())
                        .userId(memberId)
                        .build());
            }
        }

        return toDetailResponse(chat);
    }

    public void delete(int id) {
        GroupChats chat = chatRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.GROUP_CHAT_NOT_FOUND));
        chat.setStatus(0);
        chatRepository.save(chat);
    }

    private GroupChatsResponse toDetailResponse(GroupChats chat) {
        GroupChatsResponse response = chatMapper.toGroupChatsResponse(chat);
        List<GroupChatMember> members = memberRepository.findByGroupChatId(chat.getId());
        List<Users> users = new ArrayList<>();
        List<com.livestream.groupchat.dto.response.GroupMemberResponse> details = new ArrayList<>();
        for (GroupChatMember member : members) {
            userRepository.findById(member.getUserId()).ifPresent(u -> {
                users.add(u);
                details.add(com.livestream.groupchat.dto.response.GroupMemberResponse.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .urlImage(u.getUrlImage())
                        .role(member.getRole() != null ? member.getRole() : "MEMBER")
                        .build());
            });
        }
        response.setMembers(users);
        response.setMemberDetails(details);
        response.setMemberCount(users.size());
        response.setLastMessage(findLastMessage(chat.getId()));
        return response;
    }

    private GroupChatsResponse toListResponse(GroupChats chat) {
        GroupChatsResponse response = chatMapper.toGroupChatsResponse(chat);
        List<GroupChatMember> members = memberRepository.findByGroupChatId(chat.getId());
        response.setMemberCount(members.size());
        response.setLastMessage(findLastMessage(chat.getId()));
        return response;
    }

    private String resolveName(GroupChatsRequest request) {
        if (request.getName() != null && !request.getName().isBlank()) return request.getName();
        return request.getGroupName();
    }

    private List<Integer> resolveMemberIds(GroupChatsRequest request, Integer ownerId) {
        List<String> raw = request.getMemberIds() != null && !request.getMemberIds().isEmpty()
                ? request.getMemberIds()
                : request.getUserIds();

        Set<Integer> ids = new LinkedHashSet<>();
        if (raw != null) {
            for (String value : raw) {
                Integer parsed = parseInt(value);
                if (parsed != null) {
                    ids.add(parsed);
                }
            }
        }
        if (ownerId != null) {
            ids.add(ownerId);
        }
        return new ArrayList<>(ids);
    }

    private Integer parseInt(String value) {
        if (value == null || value.isBlank() || "undefined".equalsIgnoreCase(value) || "null".equalsIgnoreCase(value)) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private ChatMessagesResponse findLastMessage(int chatId) {
        ChatMessages last = chatMessagesRepository
                .findTopByChatIdAndChatTypeAndStatusOrderBySentAtDesc(chatId, 1, 1)
                .orElse(null);
        ChatMessagesResponse lastMessage = null;
        java.time.LocalDateTime lastMessageTime = null;
        if (last != null) {
            lastMessage = chatMessagesMapper.toChatMessagesResponse(last);
            if (last.getSenderId() != null && !last.getSenderId().isBlank()) {
                try {
                    int senderId = Integer.parseInt(last.getSenderId().trim());
                    userRepository.findById(senderId).ifPresent(lastMessage::setSender);
                } catch (NumberFormatException ignored) {
                }
            }
            lastMessageTime = last.getSentAt();
        }

        CallHistory lastCall = callHistoryRepository
                .findByChat(chatId, 1, org.springframework.data.domain.PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElse(null);
        if (lastCall != null && lastCall.getStartedAt() != null
                && (lastMessageTime == null || lastCall.getStartedAt().isAfter(lastMessageTime))) {
            String label = lastCall.isVideo() ? "Cuộc gọi video" : "Cuộc gọi thoại";
            String status = lastCall.getStatus() != null ? lastCall.getStatus() : "";
            String text = switch (status) {
                case "MISSED" -> label + " nhỡ";
                case "REJECTED" -> label + " bị từ chối";
                case "BUSY" -> label + " bận";
                case "CANCELLED" -> label + " đã hủy";
                case "ENDED" -> label;
                case "ACCEPTED" -> label + " đang diễn ra";
                case "RINGING" -> label + " đang gọi";
                default -> label;
            };
            Users sender = lastCall.getCaller();
            lastMessage = ChatMessagesResponse.builder()
                    .id(0)
                    .chatId(chatId)
                    .senderId(sender != null ? String.valueOf(sender.getId()) : null)
                    .sender(sender)
                    .messageText(text)
                    .sentAt(lastCall.getStartedAt())
                    .updatedAt(lastCall.getEndedAt() != null ? lastCall.getEndedAt() : lastCall.getStartedAt())
                    .chatType(1)
                    .type(99)
                    .isForward(0)
                    .receiver_id(0)
                    .isPined(0)
                    .status(1)
                    .build();
        }
        return lastMessage;
    }

    public GroupChatsResponse addMember(int groupId, int userId, String role) {
        GroupChats chat = chatRepository.findById(groupId).orElseThrow(() -> new AppException(ErrorCode.GROUP_CHAT_NOT_FOUND));
        memberRepository.findByGroupChatIdAndUserId(groupId, userId).orElseGet(() -> memberRepository.save(
                GroupChatMember.builder().groupChatId(groupId).userId(userId).role(role != null ? role : "MEMBER").build()));
        chat.setUpdatedAt(LocalDateTime.now());
        chatRepository.save(chat);
        return toDetailResponse(chat);
    }

    public GroupChatsResponse removeMember(int groupId, int userId) {
        GroupChats chat = chatRepository.findById(groupId).orElseThrow(() -> new AppException(ErrorCode.GROUP_CHAT_NOT_FOUND));
        memberRepository.findByGroupChatIdAndUserId(groupId, userId).ifPresent(memberRepository::delete);
        chat.setUpdatedAt(LocalDateTime.now());
        chatRepository.save(chat);
        return toDetailResponse(chat);
    }

    public GroupChatsResponse updateMemberRole(int groupId, int userId, String role) {
        GroupChats chat = chatRepository.findById(groupId).orElseThrow(() -> new AppException(ErrorCode.GROUP_CHAT_NOT_FOUND));
        memberRepository.findByGroupChatIdAndUserId(groupId, userId).ifPresent(m -> { m.setRole(role); memberRepository.save(m); });
        chat.setUpdatedAt(LocalDateTime.now());
        chatRepository.save(chat);
        return toDetailResponse(chat);
    }
}