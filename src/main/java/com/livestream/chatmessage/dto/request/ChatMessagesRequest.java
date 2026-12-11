package com.livestream.chatmessage.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatMessagesRequest {
    long chatId;

    String senderId;

    String messageText;

    LocalDateTime sentAt;

    LocalDateTime updatedAt;

    @Builder.Default
    Integer chatType = 0;

    @Builder.Default
    Integer type = 0;

    @Builder.Default
    Integer isForward = 0;

    @Builder.Default
    Long receiver_id = 0L;

    @Builder.Default
    Integer isPined = 0;

    @Builder.Default
    Integer status = 1;
}
