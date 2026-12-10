package com.livestream.channel.mapper;

import com.livestream.channel.dto.request.ChannelCreationRequest;
import com.livestream.channel.dto.request.ChannelUpdateRequest;
import com.livestream.channel.dto.response.ChannelResponse;
import com.livestream.channel.entity.Channel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ChannelMapper {
//    @Mapping(target = "user", ignore = true)
    Channel toChannel(ChannelCreationRequest request);

    ChannelResponse toChannelResponse(Channel channel);

    void updateChannel(@MappingTarget Channel channel, ChannelUpdateRequest request);
}
