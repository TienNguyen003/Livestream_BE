package com.livestream.chatmessage.dto.response;

import com.livestream.user.entity.Users;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatMessagesResponse {
    int id;

    long chatId;

    String senderId;

    Users sender;

    String messageText;

    LocalDateTime sentAt;

    LocalDateTime updatedAt;

    int chatType;

    int type;

    int isForward;

    long receiver_id;

    int isPined;

    int status;
}
