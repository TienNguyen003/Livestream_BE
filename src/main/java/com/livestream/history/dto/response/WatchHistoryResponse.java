package com.livestream.history.dto.response;

import com.livestream.livestream.dto.response.LivestreamResponse;
import com.livestream.user.dto.response.UserResponse;
import com.livestream.video.dto.response.VideoResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WatchHistoryResponse {
    int id;
    UserResponse user;
    LivestreamResponse livestream;
    VideoResponse video;
    LocalDateTime watchedAt;
    Integer progressSeconds;
    Integer durationSeconds;
    LocalDateTime lastViewedAt;
    Boolean completed;
}
