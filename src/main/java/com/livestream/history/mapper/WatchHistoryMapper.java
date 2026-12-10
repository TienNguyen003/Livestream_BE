package com.livestream.history.mapper;

import com.livestream.history.dto.request.WatchHistoryRequest;
import com.livestream.history.dto.response.WatchHistoryResponse;
import com.livestream.history.entity.WatchHistory;
import com.livestream.livestream.mapper.LivestreamMapper;
import com.livestream.user.mapper.UserMapper;
import com.livestream.video.mapper.VideoMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = { UserMapper.class, LivestreamMapper.class, VideoMapper.class })
public interface WatchHistoryMapper {
    WatchHistory toWatchHistory(WatchHistoryRequest request);

    WatchHistoryResponse toWatchHistoryResponse(WatchHistory watchHistory);
}
