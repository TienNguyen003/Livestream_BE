package com.livestream.video.mapper;

import com.livestream.video.dto.request.VideoCreationRequest;
import com.livestream.video.dto.request.VideoUpdateRequest;
import com.livestream.video.dto.response.VideoResponse;
import com.livestream.video.entity.Video;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface VideoMapper {
    Video toVideo(VideoCreationRequest request);

    VideoResponse toVideoResponse(Video video);

    void updateVideo(@MappingTarget Video video, VideoUpdateRequest request);
}
