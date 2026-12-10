package com.livestream.reward.mapper;

import org.mapstruct.Mapper;

import com.livestream.reward.dto.response.MissionResponse;
import com.livestream.gift.entity.Gift;
import com.livestream.reward.entity.Mission;

@Mapper(componentModel = "spring")
public interface MissionMapper {
    MissionResponse toMissionResponse(Mission mission);

    default MissionResponse.RewardGiftInfo toGiftInfo(Gift gift) {
        if (gift == null)
            return null;
        return MissionResponse.RewardGiftInfo.builder()
                .id(gift.getId())
                .name(gift.getName())
                .color(gift.getColor())
                .iconUrl(gift.getIconUrl())
                .build();
    }
}
