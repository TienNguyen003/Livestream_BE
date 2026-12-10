package com.livestream.clip.dto.response;

import com.livestream.channel.dto.response.ChannelResponse;
import com.livestream.livestream.dto.response.LivestreamResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ClipResponse {
    int id;
    LivestreamResponse livestream;
    ChannelResponse channel;
    String title;
    String startTime;
    String endTime;
    String videoUrl;
    String thumbnailUrl;
    String status;

    int view;
}
