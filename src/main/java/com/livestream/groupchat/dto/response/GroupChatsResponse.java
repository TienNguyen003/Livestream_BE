package com.livestream.groupchat.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

import com.livestream.chatmessage.dto.response.ChatMessagesResponse;
import com.livestream.user.entity.Users;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GroupChatsResponse {
    int id;

    String name;
    String groupName;

    Integer ownerId;

    String urlImage;

    List<Users> members;
    List<GroupMemberResponse> memberDetails;
    Integer memberCount;

    ChatMessagesResponse lastMessage;

    LocalDateTime createdAt;

    LocalDateTime updatedAt;

    int status;
}
