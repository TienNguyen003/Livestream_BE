package com.livestream.moderator.mapper;

import com.livestream.moderator.dto.request.ModeratorRequest;
import com.livestream.moderator.dto.response.ModeratorResponse;
import com.livestream.moderator.entity.Moderator;
import com.livestream.channel.mapper.ChannelMapper;
import com.livestream.user.mapper.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = { UserMapper.class, ChannelMapper.class })
public interface ModeratorMapper {
    Moderator toModerator(ModeratorRequest request);

    ModeratorResponse toModeratorResponse(Moderator moderator);
}
