package com.livestream.usergift.dto.response;

import com.livestream.channel.dto.response.ChannelResponse;
import com.livestream.user.dto.response.UserResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import com.livestream.gift.dto.response.GiftResponse;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserGiftResponse {
    int id;
    UserResponse user;
    ChannelResponse channel;
    GiftResponse gift;
    int quantity;
    LocalDateTime sentAt;
}
