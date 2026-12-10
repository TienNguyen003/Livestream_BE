package com.livestream.gift.mapper;

import com.livestream.gift.dto.request.GiftRequest;
import com.livestream.gift.dto.response.GiftResponse;
import com.livestream.gift.entity.Gift;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GiftMapper {
    Gift toGift(GiftRequest request);

    GiftResponse toGiftResponse(Gift gift);

    void updateGift(@MappingTarget Gift gift, GiftRequest request);
}
