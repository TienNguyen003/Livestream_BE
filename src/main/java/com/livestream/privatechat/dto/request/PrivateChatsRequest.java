package com.livestream.privatechat.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PrivateChatsRequest {
    String userOneId;

    String userTwoId;

    LocalDateTime createdAt;

    LocalDateTime updatedAt;

    @Builder.Default
    Integer isPinned = 0;

    @Builder.Default
    Integer status = 1;
}
