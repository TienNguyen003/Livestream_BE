package com.livestream.notification.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.livestream.notification.dto.request.NotificationRequest;
import com.livestream.notification.dto.response.NotificationResponse;
import com.livestream.notification.entity.Notification;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.notification.mapper.NotificationMapper;
import com.livestream.notification.repository.NotificationRepository;
import com.livestream.user.repository.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationService {
    NotificationRepository notificationRepository;
    UserRepository userRepository;
    NotificationMapper notificationMapper;

    public NotificationResponse createNotification(NotificationRequest request) {
        Users user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Notification notification = notificationMapper.toNotification(request);
        notification.setUser(user);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        return notificationMapper.toNotificationResponse(notificationRepository.save(notification));
    }

    /**
     * Gui thong bao truc tiep cho mot nguoi dung (dung trong cac luong nghiep vu
     * nhu follow / subscribe / livestream len song).
     */
    public void notify(Users recipient, String type, String message) {
        if (recipient == null) {
            return;
        }
        Notification notification = Notification.builder()
                .user(recipient)
                .type(type)
                .message(message)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);
    }

    public Page<NotificationResponse> getMyNotifications(Pageable pageable) {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        Users user = userRepository.findByUsername(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        return notificationRepository.findByUserId(user.getId(), pageable)
                .map(notificationMapper::toNotificationResponse);
    }

    public void markAsRead(int id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.NOTIFICATION_NOT_EXISTED));

        notification.setRead(true);
        notificationRepository.save(notification);
    }
    @org.springframework.transaction.annotation.Transactional
    public void markAllAsRead() {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        Users user = userRepository.findByUsername(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        notificationRepository.markAllAsRead(user.getId());
    }

    public long getUnreadCount() {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        Users user = userRepository.findByUsername(name)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        return notificationRepository.countByUserIdAndIsReadFalse(user.getId());
    }


    public void deleteNotification(int id) {
        if (!notificationRepository.existsById(id)) {
            throw new AppException(ErrorCode.NOTIFICATION_NOT_EXISTED);
        }
        notificationRepository.deleteById(id);
    }
}
