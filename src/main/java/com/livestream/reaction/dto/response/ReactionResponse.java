package com.livestream.reaction.dto.response;

import com.livestream.livestream.dto.response.LivestreamResponse;
import com.livestream.user.dto.response.UserResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReactionResponse {
    int id;
    UserResponse user;
    LivestreamResponse livestream;
    String type;
    LocalDateTime createdAt;
}
