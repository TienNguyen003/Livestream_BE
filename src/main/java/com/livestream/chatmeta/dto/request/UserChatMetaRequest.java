package com.livestream.chatmeta.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserChatMetaRequest {
    String userId;

    long chatId;

    LocalDateTime lastSeenAt;

    LocalDateTime leftAt;

    LocalDateTime deletedAt;

    LocalDateTime lastTimeMessage;

    @Builder.Default
    Integer unreadCount = 0;

    @Builder.Default
    Integer chatType = 0;

    @Builder.Default
    Integer isMuted = 0;
}
