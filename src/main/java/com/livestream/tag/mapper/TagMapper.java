package com.livestream.tag.mapper;

import com.livestream.tag.dto.request.TagRequest;
import com.livestream.tag.dto.response.TagResponse;
import com.livestream.tag.entity.Tag;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TagMapper {
    Tag toTag(TagRequest request);

    TagResponse toTagResponse(Tag tag);

    void updateTag(@MappingTarget Tag tag, TagRequest request);
}
