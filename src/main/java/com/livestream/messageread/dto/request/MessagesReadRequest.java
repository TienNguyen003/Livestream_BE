package com.livestream.messageread.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MessagesReadRequest {
    long chatId;

    long messageId;

    @Builder.Default
    Integer chatType = 0;

    String userId;

    LocalDateTime read_at;

    @Builder.Default
    Integer isRead = 0;
}
