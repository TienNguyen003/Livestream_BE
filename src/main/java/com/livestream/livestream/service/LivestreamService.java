package com.livestream.livestream.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.livestream.livestream.dto.request.LivestreamCreationRequest;
import com.livestream.livestream.dto.request.LivestreamUpdateRequest;
import com.livestream.livestream.dto.response.LivestreamResponse;
import com.livestream.common.websocket.LivestreamStatus;
import com.livestream.category.entity.Category;
import com.livestream.channel.entity.Channel;
import com.livestream.follower.entity.Follower;
import com.livestream.livestream.entity.Livestream;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.livestream.mapper.LivestreamMapper;
import com.livestream.category.repository.CategoryRepository;
import com.livestream.channel.repository.ChannelRepository;
import com.livestream.follower.repository.FollowerRepository;
import com.livestream.livestream.repository.LivestreamRepository;
import com.livestream.user.repository.UserRepository;
import com.livestream.chat.service.ChatService;
import com.livestream.notification.service.NotificationService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LivestreamService {

    public static final String STATUS_LIVE = "LIVE";
    public static final String STATUS_ENDED = "ENDED";
    public static final String STATUS_SCHEDULED = "SCHEDULED";
    public static final String STATUS_OFFLINE = "OFFLINE";

    LivestreamRepository livestreamRepository;
    ChannelRepository channelRepository;
    CategoryRepository categoryRepository;
    FollowerRepository followerRepository;
    UserRepository userRepository;
    LivestreamMapper livestreamMapper;
    NotificationService notificationService;
    ChatService chatService;
    SimpMessagingTemplate messagingTemplate;

    @Transactional
    public LivestreamResponse createLivestream(LivestreamCreationRequest request) {
        Channel channel = channelRepository.findById(request.getChannelId())
                .orElseThrow(() -> new AppException(ErrorCode.CHANNEL_NOT_EXISTED));

        requireChannelOwner(channel);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_EXISTED));

        Livestream livestream = livestreamMapper.toLivestream(request);
        livestream.setChannel(channel);
        livestream.setCategory(category);
        livestream.setViewersCount(0);

        if (livestream.getVisibility() == null || livestream.getVisibility().isBlank()) {
            livestream.setVisibility("PUBLIC");
        }

        LocalDateTime now = LocalDateTime.now();
        boolean scheduled = request.getScheduledStartTime() != null && request.getScheduledStartTime().isAfter(now);

        if (scheduled) {
            livestream.setStatus(STATUS_SCHEDULED);
            livestream.setScheduledStartTime(request.getScheduledStartTime());
            livestream.setStartedAt(null);
        } else {
            livestream.setStatus(STATUS_LIVE);
            livestream.setStartedAt(now);
            livestream.setEndedAt(null);
        }

        Livestream saved = livestreamRepository.save(livestream);

        if (STATUS_LIVE.equals(saved.getStatus())) {
            channel.setLiveStreaming(true);
            channelRepository.save(channel);
            broadcastStatus(saved, STATUS_LIVE);
            // Tao ngay luon (khong qua buoc start) van phai thong bao cho follower
            chatService.broadcastSystemMessage(saved.getId(),
                    (channel.getName() != null ? channel.getName() : "Kênh") + " đã bắt đầu phát trực tiếp!");
            notifyFollowersOnGoLive(saved, channel);
        }

        return livestreamMapper.toLivestreamResponse(saved);
    }

    @Transactional
    public LivestreamResponse updateLivestream(int id, LivestreamUpdateRequest request) {
        Livestream livestream = livestreamRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.LIVESTREAM_NOT_EXISTED));

        requireChannelOwner(livestream.getChannel());

        livestreamMapper.updateLivestream(livestream, request);

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_EXISTED));
            livestream.setCategory(category);
        }

        if (STATUS_ENDED.equals(request.getStatus()) && livestream.getEndedAt() == null) {
            livestream.setEndedAt(LocalDateTime.now());
        }

        return livestreamMapper.toLivestreamResponse(livestreamRepository.save(livestream));
    }

    /**
     * Bat dau phat song: chi chu kenh, chuyen trang thai sang LIVE, broadcast cho
     * nguoi xem va thong bao cho follower.
     */
    @Transactional
    public LivestreamResponse startLivestream(int id) {
        Livestream livestream = livestreamRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.LIVESTREAM_NOT_EXISTED));

        Channel channel = livestream.getChannel();
        requireChannelOwner(channel);

        if (STATUS_LIVE.equals(livestream.getStatus())) {
            return livestreamMapper.toLivestreamResponse(livestream);
        }

        LocalDateTime now = LocalDateTime.now();
        livestream.setStatus(STATUS_LIVE);
        if (livestream.getStartedAt() == null) {
            livestream.setStartedAt(now);
        }
        livestream.setEndedAt(null);

        Livestream saved = livestreamRepository.save(livestream);

        channel.setLiveStreaming(true);
        channelRepository.save(channel);

        broadcastStatus(saved, STATUS_LIVE);
        chatService.broadcastSystemMessage(saved.getId(),
                (channel.getName() != null ? channel.getName() : "Kênh") + " đã bắt đầu phát trực tiếp!");
        notifyFollowersOnGoLive(saved, channel);

        return livestreamMapper.toLivestreamResponse(saved);
    }

    /**
     * Ket thuc phat song: chi chu kenh.
     */
    @Transactional
    public LivestreamResponse endLivestream(int id) {
        Livestream livestream = livestreamRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.LIVESTREAM_NOT_EXISTED));

        Channel channel = livestream.getChannel();
        requireChannelOwner(channel);

        livestream.setStatus(STATUS_ENDED);
        livestream.setEndedAt(LocalDateTime.now());
        Livestream saved = livestreamRepository.save(livestream);

        channel.setLiveStreaming(false);
        channelRepository.save(channel);

        broadcastStatus(saved, STATUS_OFFLINE);
        chatService.broadcastSystemMessage(saved.getId(), "Buổi phát trực tiếp đã kết thúc. Hẹn gặp lại!");

        return livestreamMapper.toLivestreamResponse(saved);
    }

    public LivestreamResponse getLivestream(int id) {
        return livestreamMapper.toLivestreamResponse(
                livestreamRepository.findById(id)
                        .orElseThrow(() -> new AppException(ErrorCode.LIVESTREAM_NOT_EXISTED)));
    }

    public Page<LivestreamResponse> getAllLivestreams(Pageable pageable) {
        return livestreamRepository.findAll(pageable)
                .map(livestreamMapper::toLivestreamResponse);
    }

    public Page<LivestreamResponse> getLivestreamsByChannel(int channelId, Pageable pageable) {
        return livestreamRepository.findByChannelId(channelId, pageable)
                .map(livestreamMapper::toLivestreamResponse);
    }

    public Page<LivestreamResponse> getLivestreamsByStatus(String status, Pageable pageable) {
        return livestreamRepository.findByStatus(status, pageable)
                .map(livestreamMapper::toLivestreamResponse);
    }

    public Page<LivestreamResponse> getLivestreamsByCategory(int categoryId, Pageable pageable) {
        return livestreamRepository.findByCategoryId(categoryId, pageable)
                .map(livestreamMapper::toLivestreamResponse);
    }

    @Transactional
    public void deleteLivestream(int id) {
        Livestream livestream = livestreamRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.LIVESTREAM_NOT_EXISTED));

        requireChannelOwner(livestream.getChannel());
        livestreamRepository.delete(livestream);
    }

    /**
     * Kiem tra nguoi dung hien tai co phai chu kenh khong.
     */
    private void requireChannelOwner(Channel channel) {
        var context = SecurityContextHolder.getContext();
        if (context == null || context.getAuthentication() == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        String username = context.getAuthentication().getName();
        Users user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (channel == null || channel.getUser() == null || channel.getUser().getId() != user.getId()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }

    private void broadcastStatus(Livestream livestream, String status) {
        LivestreamStatus payload = LivestreamStatus.builder()
                .livestreamId(livestream.getId())
                .status(status)
                .viewersCount(livestream.getViewersCount())
                .channelName(livestream.getChannel() != null ? livestream.getChannel().getName() : null)
                .build();
        messagingTemplate.convertAndSend("/receive/livestream/status", payload);
        if (livestream.getChannel() != null) {
            messagingTemplate.convertAndSend(
                    "/receive/livestream/" + livestream.getChannel().getId() + "/status",
                    payload);
        }
    }

    /**
     * Thong bao cho tat ca follower khi kenh len song.
     */
    private void notifyFollowersOnGoLive(Livestream livestream, Channel channel) {
        List<Follower> followers = followerRepository.findByChannelId(channel.getId());
        String channelName = channel.getName() != null ? channel.getName() : "Kênh bạn theo dõi";
        String message = channelName + " đang phát trực tiếp: " + livestream.getTitle();

        for (Follower follower : followers) {
            if (follower.getFollower() == null) {
                continue;
            }
            notificationService.notify(follower.getFollower(), "LIVESTREAM_STARTED", message);
            java.util.Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("type", "LIVESTREAM_STARTED");
            payload.put("livestreamId", livestream.getId());
            payload.put("channelId", channel.getId());
            payload.put("title", livestream.getTitle());
            payload.put("timestamp", LocalDateTime.now().toString());
            messagingTemplate.convertAndSend(
                    "/receive/notifications/" + follower.getFollower().getId(),
                    (Object) payload);
        }
    }
}
