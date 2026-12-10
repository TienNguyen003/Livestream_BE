package com.livestream.ban.dto.response;

import com.livestream.ban.entity.BanType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BanResponse {
    int id;
    int channelId;
    String channelName;
    int userId;
    String username;
    int bannedById;
    String bannedByName;
    String reason;
    BanType banType;
    LocalDateTime expiresAt;
    LocalDateTime createdAt;
}
