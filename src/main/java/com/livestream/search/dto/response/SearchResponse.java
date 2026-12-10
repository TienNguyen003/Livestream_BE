package com.livestream.search.dto.response;

import com.livestream.channel.dto.response.ChannelResponse;
import com.livestream.livestream.dto.response.LivestreamResponse;
import com.livestream.video.dto.response.VideoResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SearchResponse {
    List<ChannelResponse> channels;
    List<LivestreamResponse> livestreams;
    List<VideoResponse> videos;
    int totalResults;
}
