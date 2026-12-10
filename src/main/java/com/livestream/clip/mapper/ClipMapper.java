package com.livestream.clip.mapper;

import com.livestream.clip.dto.request.ClipCreationRequest;
import com.livestream.clip.dto.response.ClipResponse;
import com.livestream.clip.entity.Clip;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClipMapper {
    Clip toClip(ClipCreationRequest request);

    ClipResponse toClipResponse(Clip clip);
}
