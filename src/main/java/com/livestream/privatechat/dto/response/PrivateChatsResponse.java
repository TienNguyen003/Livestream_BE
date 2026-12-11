package com.livestream.privatechat.dto.response;

import com.livestream.chatmessage.dto.response.ChatMessagesResponse;
import com.livestream.user.entity.Users;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PrivateChatsResponse {
    int id;

    Users userOneId;

    Users userTwoId;

    LocalDateTime createdAt;

    LocalDateTime updatedAt;

    int isPinned;

    int status;

    ChatMessagesResponse lastMessage;
}
