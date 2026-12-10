package com.livestream.moderator.dto.response;

import com.livestream.channel.dto.response.ChannelResponse;
import com.livestream.user.dto.response.UserResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ModeratorResponse {
    int id;
    UserResponse user;
    ChannelResponse channel;
    LocalDateTime assignedAt;
}
