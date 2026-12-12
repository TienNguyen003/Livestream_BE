package com.livestream.call.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CallParticipantResponse {
    Integer userId;
    String name;
    String avatar;
    String status;
    LocalDateTime joinedAt;
    LocalDateTime leftAt;
}
