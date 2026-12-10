package com.livestream.chat.dto.response;

import com.livestream.livestream.dto.response.LivestreamResponse;
import com.livestream.user.dto.response.UserResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatCommentResponse {
    int id;
    LivestreamResponse livestream;
    UserResponse user;
    String message;
    boolean isPinned;

    LocalDateTime createdAt;
}
