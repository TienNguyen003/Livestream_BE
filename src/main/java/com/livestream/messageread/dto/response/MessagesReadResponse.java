package com.livestream.messageread.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MessagesReadResponse {
    int id;

    long chatId;

    long messageId;

    int chatType;

    String userId;

    LocalDateTime read_at;

    int isRead;
}
