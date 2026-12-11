package com.livestream.usersession.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserSessionRequest {
    String userId;

    String deviceInfo;

    LocalDateTime loginAt;

    LocalDateTime logoutAt;

    @Builder.Default
    Integer isLoggedIn = 0;
}
