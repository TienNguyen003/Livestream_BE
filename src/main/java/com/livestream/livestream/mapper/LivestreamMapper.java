package com.livestream.livestream.mapper;

import com.livestream.livestream.dto.request.LivestreamCreationRequest;
import com.livestream.livestream.dto.request.LivestreamUpdateRequest;
import com.livestream.livestream.dto.response.LivestreamResponse;
import com.livestream.livestream.entity.Livestream;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface LivestreamMapper {
    Livestream toLivestream(LivestreamCreationRequest request);

    LivestreamResponse toLivestreamResponse(Livestream livestream);

    void updateLivestream(@MappingTarget Livestream livestream, LivestreamUpdateRequest request);
}
