package com.livestream.notification.dto.response;

import com.livestream.user.dto.response.UserResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NotificationResponse {
    int id;
    UserResponse user;
    String type;
    String message;
    boolean isRead;
    LocalDateTime createdAt;
}
