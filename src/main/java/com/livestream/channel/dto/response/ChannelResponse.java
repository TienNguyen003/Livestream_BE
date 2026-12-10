package com.livestream.channel.dto.response;

import com.livestream.user.dto.response.UserResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChannelResponse {
    int id;
    UserResponse user;
    String name;
    String description;
    String avatarUrl;
    String bannerUrl;
    int followersCount;
}
