package com.livestream.follower.service;

import com.livestream.channel.entity.Channel;
import com.livestream.follower.entity.Follower;
import com.livestream.livestream.entity.Livestream;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.channel.repository.ChannelRepository;
import com.livestream.follower.repository.FollowerRepository;
import com.livestream.livestream.repository.LivestreamRepository;
import com.livestream.user.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageImpl;
import com.livestream.notification.service.NotificationService;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FollowerService {
        LivestreamRepository livestreamRepository;
        FollowerRepository followerRepository;
        ChannelRepository channelRepository;
        UserRepository userRepository;
        com.livestream.notification.service.NotificationService notificationService;
        SimpMessagingTemplate messagingTemplate;

        @Transactional
        public void followChannel(int channelId) {
                var context = SecurityContextHolder.getContext();
                String name = context.getAuthentication().getName();

                Users user = userRepository.findByUsername(name)
                                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

                Channel channel = channelRepository.findById(channelId)
                                .orElseThrow(() -> new AppException(ErrorCode.CHANNEL_NOT_EXISTED));

                if (followerRepository.existsByFollowerIdAndChannelId(user.getId(), channelId)) {
                        throw new AppException(ErrorCode.ALREADY_FOLLOWING);
                }

                Follower follower = Follower.builder()
                                .follower(user)
                                .channel(channel)
                                .createdAt(LocalDateTime.now())
                                .build();

                followerRepository.save(follower);

                // Update followers count
                channel.setFollowersCount(channel.getFollowersCount() + 1);
                channelRepository.save(channel);

                // Thong bao cho chu kenh + broadcast realtime
                Users owner = channel.getUser();
                if (owner != null && owner.getId() != user.getId()) {
                        notificationService.notify(
                                        owner,
                                        "NEW_FOLLOWER",
                                        user.getUsername() + " đã theo dõi kênh của bạn.");
                        broadcastFollowEvent(owner.getId(), channelId, user);
                }
        }

        public void unfollowChannel(int channelId) {
                var context = SecurityContextHolder.getContext();
                String name = context.getAuthentication().getName();

                Users user = userRepository.findByUsername(name)
                                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

                Follower follower = followerRepository.findByFollowerIdAndChannelId(user.getId(), channelId)
                                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOLLOWING));

                followerRepository.delete(follower);

                // Update followers count
                Channel channel = channelRepository.findById(channelId)
                                .orElseThrow(() -> new AppException(ErrorCode.CHANNEL_NOT_EXISTED));
                channel.setFollowersCount(Math.max(0, channel.getFollowersCount() - 1));
                channelRepository.save(channel);
        }

        public boolean isFollowing(int channelId) {
                var context = SecurityContextHolder.getContext();
                String name = context.getAuthentication().getName();

                Users user = userRepository.findByUsername(name)
                                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

                return followerRepository.existsByFollowerIdAndChannelId(user.getId(), channelId);
        }

        public Page<Follower> getFollowersByChannel(int channelId, Pageable pageable) {
                // Verify channel exists
                channelRepository.findById(channelId)
                                .orElseThrow(() -> new AppException(ErrorCode.CHANNEL_NOT_EXISTED));

                return followerRepository.findByChannelId(channelId, pageable);
        }

        public Page<Follower> getMyFollowing(Pageable pageable) {
                var context = SecurityContextHolder.getContext();
                String name = context.getAuthentication().getName();

                Users user = userRepository.findByUsername(name)
                                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

                Page<Follower> followPage = followerRepository.findByFollowerId(user.getId(), pageable);
                List<Follower> follow = followPage.getContent();

                for (Follower f : follow) {
                        List<Livestream> livestream = livestreamRepository
                                        .findByChannelId(f.getChannel().getId(), pageable).getContent();
                        if (livestream.size() > 0 && livestream.get(0) != null) {
                                f.getChannel().setLiveStreaming(true);
                                f.setLivestreamID(livestream.get(0).getId());
                                f.setLivestreamTitle(livestream.get(0).getTitle());
                                f.setThumbnailUrl(livestream.get(0).getThumbnailUrl());
                                f.setViewersCount(String.valueOf(livestream.get(0).getViewersCount()));
                        }
                }

                return new PageImpl<>(follow, pageable, followPage.getTotalElements());
        }

        public long getFollowerCount(int channelId) {
                return followerRepository.countByChannelId(channelId);
        }

        /**
         * Broadcast su kien follow moi toi chu kenh + toi room cua kenh do.
         */
        private void broadcastFollowEvent(int ownerId, int channelId, Users follower) {
                java.util.Map<String, Object> payload = new java.util.HashMap<>();
                payload.put("type", "NEW_FOLLOWER");
                payload.put("channelId", channelId);
                payload.put("followerId", follower.getId());
                payload.put("followerUsername", follower.getUsername());
                payload.put("followerAvatar", follower.getUrlImage());
                payload.put("timestamp", LocalDateTime.now().toString());

                messagingTemplate.convertAndSend("/receive/notifications/" + ownerId, (Object) payload);
                messagingTemplate.convertAndSend("/receive/follow/" + channelId, (Object) payload);
        }
}
