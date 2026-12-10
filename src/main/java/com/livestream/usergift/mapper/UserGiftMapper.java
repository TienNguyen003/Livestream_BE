package com.livestream.usergift.mapper;

import com.livestream.usergift.dto.response.UserGiftResponse;
import com.livestream.usergift.entity.UserGift;
import com.livestream.channel.mapper.ChannelMapper;
import com.livestream.user.mapper.UserMapper;
import org.mapstruct.Mapper;
import com.livestream.gift.mapper.GiftMapper;

@Mapper(componentModel = "spring", uses = { UserMapper.class, ChannelMapper.class, GiftMapper.class })
public interface UserGiftMapper {
    UserGiftResponse toUserGiftResponse(UserGift userGift);
}
