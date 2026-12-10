package com.livestream.report.dto.response;

import com.livestream.livestream.dto.response.LivestreamResponse;
import com.livestream.user.dto.response.UserResponse;
import com.livestream.video.dto.response.VideoResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportResponse {
    int id;
    UserResponse reporter;
    UserResponse targetUser;
    LivestreamResponse livestream;
    VideoResponse video;
    String reason;
    String status;
    LocalDateTime createdAt;
}
