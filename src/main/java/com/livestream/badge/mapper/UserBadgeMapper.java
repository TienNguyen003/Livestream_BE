package com.livestream.badge.mapper;

import com.livestream.badge.dto.response.UserBadgeResponse;
import com.livestream.badge.entity.UserBadge;
import com.livestream.user.mapper.UserMapper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { BadgeMapper.class, UserMapper.class })
public interface UserBadgeMapper {
    UserBadgeResponse toUserBadgeResponse(UserBadge userBadge);
}
