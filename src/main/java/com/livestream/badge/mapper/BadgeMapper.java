package com.livestream.badge.mapper;

import com.livestream.badge.dto.request.BadgeRequest;
import com.livestream.badge.dto.response.BadgeResponse;
import com.livestream.badge.entity.Badge;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface BadgeMapper {
    Badge toBadge(BadgeRequest request);

    BadgeResponse toBadgeResponse(Badge badge);

    void updateBadge(@MappingTarget Badge badge, BadgeRequest request);
}
