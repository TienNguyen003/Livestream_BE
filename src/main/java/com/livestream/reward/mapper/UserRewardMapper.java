package com.livestream.reward.mapper;

import com.livestream.reward.dto.response.UserRewardResponse;
import com.livestream.reward.entity.UserReward;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserRewardMapper {
    UserRewardResponse toUserRewardResponse(UserReward userReward);
}
