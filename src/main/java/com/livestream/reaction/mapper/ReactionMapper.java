package com.livestream.reaction.mapper;

import org.mapstruct.Mapper;

import com.livestream.reaction.dto.request.ReactionRequest;
import com.livestream.reaction.dto.response.ReactionResponse;
import com.livestream.reaction.entity.Reaction;
import com.livestream.livestream.mapper.LivestreamMapper;
import com.livestream.user.mapper.UserMapper;

@Mapper(componentModel = "spring", uses = { UserMapper.class, LivestreamMapper.class })
public interface ReactionMapper {
    Reaction toReaction(ReactionRequest request);

    ReactionResponse toReactionResponse(Reaction reaction);
}
