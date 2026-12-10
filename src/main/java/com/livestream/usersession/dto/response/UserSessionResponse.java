package com.livestream.usersession.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserSessionResponse {
    int id;

    String userId;

    String deviceInfo;

    LocalDateTime loginAt;

    LocalDateTime logoutAt;

    int isLoggedIn;
}
