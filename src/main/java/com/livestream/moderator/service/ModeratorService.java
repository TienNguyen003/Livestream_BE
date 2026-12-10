package com.livestream.moderator.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.livestream.moderator.dto.request.ModeratorRequest;
import com.livestream.moderator.dto.response.ModeratorResponse;
import com.livestream.channel.entity.Channel;
import com.livestream.moderator.entity.Moderator;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.moderator.mapper.ModeratorMapper;
import com.livestream.channel.repository.ChannelRepository;
import com.livestream.moderator.repository.ModeratorRepository;
import com.livestream.user.repository.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ModeratorService {
    ModeratorRepository moderatorRepository;
    ChannelRepository channelRepository;
    UserRepository userRepository;
    ModeratorMapper moderatorMapper;

    public ModeratorResponse assignModerator(ModeratorRequest request) {
        Users user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Channel channel = channelRepository.findById(request.getChannelId())
                .orElseThrow(() -> new AppException(ErrorCode.CHANNEL_NOT_EXISTED));

        if (moderatorRepository.existsByUserIdAndChannelId(request.getUserId(), request.getChannelId())) {
            throw new AppException(ErrorCode.ALREADY_MODERATOR);
        }

        Moderator moderator = Moderator.builder()
                .user(user)
                .channel(channel)
                .assignedAt(LocalDateTime.now())
                .build();

        return moderatorMapper.toModeratorResponse(moderatorRepository.save(moderator));
    }

    public List<ModeratorResponse> getChannelModerators(int channelId) {
        if (!channelRepository.existsById(channelId)) {
            throw new AppException(ErrorCode.CHANNEL_NOT_EXISTED);
        }

        return moderatorRepository.findByChannelId(channelId).stream()
                .map(moderatorMapper::toModeratorResponse)
                .toList();
    }

    public void removeModerator(int userId, int channelId) {
        Moderator moderator = moderatorRepository.findByUserIdAndChannelId(userId, channelId)
                .orElseThrow(() -> new AppException(ErrorCode.MODERATOR_NOT_EXISTED));

        moderatorRepository.delete(moderator);
    }

    public boolean isModerator(int userId, int channelId) {
        return moderatorRepository.existsByUserIdAndChannelId(userId, channelId);
    }
}
