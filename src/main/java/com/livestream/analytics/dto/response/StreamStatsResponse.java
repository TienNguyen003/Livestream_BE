package com.livestream.analytics.dto.response;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

/**
 * Thong ke chi tiet cho tung buoi livestream cua mot kenh.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StreamStatsResponse {
    int livestreamId;
    String title;
    String status;
    String visibility;
    int viewersCount;
    LocalDateTime startedAt;
    LocalDateTime endedAt;
    LocalDateTime scheduledStartTime;
    /** Thoi luong phat song tinh theo giay (0 neu chua ket thuc). */
    long durationSeconds;
}
