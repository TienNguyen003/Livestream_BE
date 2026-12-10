package com.livestream.livestream.dto.response;

import com.livestream.category.dto.response.CategoryResponse;
import com.livestream.channel.dto.response.ChannelResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LivestreamResponse {
    int id;
    ChannelResponse channel;
    CategoryResponse category;
    String title;
    int viewersCount;
    String status;
    LocalDateTime startedAt;
    LocalDateTime endedAt;
    String streamUrl;
    String thumbnailUrl;
    String description;
    String visibility;
    LocalDateTime scheduledStartTime;

}
