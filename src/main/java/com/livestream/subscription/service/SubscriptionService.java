package com.livestream.subscription.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.livestream.subscription.dto.request.SubscriptionRequest;
import com.livestream.subscription.dto.response.SubscriptionResponse;
import com.livestream.channelsubpackage.dto.response.SubscriptionPackageResponse;
import com.livestream.subscription.entity.Subscription;
import com.livestream.channelsubpackage.entity.SubscriptionPackage;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.subscription.mapper.SubscriptionMapper;
import com.livestream.channelsubpackage.mapper.SubscriptionPackageMapper;
import com.livestream.channel.repository.ChannelRepository;
import com.livestream.channelsubpackage.repository.SubscriptionPackageRepository;
import com.livestream.subscription.repository.SubscriptionRepository;
import com.livestream.user.repository.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.annotation.Transactional;
import com.livestream.notification.service.NotificationService;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubscriptionService {
    SubscriptionRepository subscriptionRepository;
    ChannelRepository channelRepository;
    UserRepository userRepository;
    SubscriptionMapper subscriptionMapper;
    SubscriptionPackageRepository subscriptionPackageRepository;
    SubscriptionPackageMapper subscriptionPackageMapper;
    com.livestream.notification.service.NotificationService notificationService;
    SimpMessagingTemplate messagingTemplate;

    @Transactional
    public SubscriptionResponse subscribe(SubscriptionRequest request) {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        Users user = userRepository.findByUsername(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        SubscriptionPackage subscriptionPackage = subscriptionPackageRepository.findById(request.getPackageId())
                .orElseThrow(() -> new AppException(ErrorCode.PACKAGE_NOT_FOUND));

        if (subscriptionRepository.findByUserIdAndSubscriptionPackage_Id(user.getId(), request.getPackageId())
                .isPresent()) {
            throw new AppException(ErrorCode.ALREADY_SUBSCRIBED, subscriptionPackage.getTierName(), subscriptionPackage.getChannel().getName());
        }

        Subscription subscription = subscriptionMapper.toSubscription(request);
        subscription.setUser(user);
        subscription.setSubscriptionPackage(subscriptionPackage);
        subscription.setStartedAt(LocalDateTime.now());
        subscription.setStatus("ACTIVE");
        subscription.setCreatedAt(LocalDateTime.now());
        subscription.setUpdatedAt(LocalDateTime.now());
        subscription.setMonths(request.getMonths());
        subscription.setNextBillingAt(LocalDateTime.now().plusMonths(Math.max(1, request.getMonths())));

        Subscription saved = subscriptionRepository.save(subscription);

        // Thong bao cho chu kenh ve nguoi dang ky moi
        Users owner = subscriptionPackage.getChannel() != null ? subscriptionPackage.getChannel().getUser() : null;
        int channelId = subscriptionPackage.getChannel() != null ? subscriptionPackage.getChannel().getId() : 0;
        if (owner != null) {
            notificationService.notify(
                    owner,
                    "NEW_SUBSCRIBER",
                    user.getUsername() + " đã đăng ký gói " + subscriptionPackage.getTierName() + ".");
        }
        if (channelId > 0) {
            java.util.Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("type", "NEW_SUBSCRIBER");
            payload.put("channelId", channelId);
            payload.put("packageId", subscriptionPackage.getId());
            payload.put("tierName", subscriptionPackage.getTierName());
            payload.put("subscriberUsername", user.getUsername());
            payload.put("subscriberAvatar", user.getUrlImage());
            payload.put("timestamp", LocalDateTime.now().toString());
            messagingTemplate.convertAndSend("/receive/subscription/" + channelId, (Object) payload);
            if (owner != null) {
                messagingTemplate.convertAndSend("/receive/notifications/" + owner.getId(), (Object) payload);
            }
        }

        return subscriptionMapper.toSubscriptionResponse(saved);
    }

    public Page<SubscriptionResponse> getMySubscriptions(Pageable pageable) {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        Users user = userRepository.findByUsername(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        return subscriptionRepository.findByUserId(user.getId(), pageable)
                .map(subscriptionMapper::toSubscriptionResponse);
    }

    public Page<SubscriptionResponse> getChannelSubscriptions(int channelId, Pageable pageable) {
        if (!channelRepository.existsById(channelId)) {
            throw new AppException(ErrorCode.CHANNEL_NOT_EXISTED);
        }

        return subscriptionRepository.findBySubscriptionPackage_Channel_Id(channelId, pageable)
                .map(subscriptionMapper::toSubscriptionResponse);
    }

    @Transactional
    public void cancelSubscription(int subscriptionId) {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        Users user = userRepository.findByUsername(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .filter(sub -> sub.getUser().getId() == user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.SUBSCRIPTION_NOT_EXISTED));

        subscription.setStatus("CANCELED");
        subscription.setEndedAt(LocalDateTime.now());
        subscription.setUpdatedAt(LocalDateTime.now());
        subscriptionRepository.save(subscription);
    }

    public long getSubscriberCount(int channelId) {
        if (!channelRepository.existsById(channelId)) {
            throw new AppException(ErrorCode.CHANNEL_NOT_EXISTED);
        }
        return subscriptionRepository.countBySubscriptionPackage_Channel_Id(channelId);
    }

    public SubscriptionPackageResponse getPackageInfo(int packageId) {
        SubscriptionPackage subscriptionPackage = subscriptionPackageRepository.findById(packageId)
                .orElseThrow(() -> new AppException(ErrorCode.PACKAGE_NOT_FOUND));
        return subscriptionPackageMapper.toResponse(subscriptionPackage);
    }
}
