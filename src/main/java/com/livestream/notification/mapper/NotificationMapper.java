package com.livestream.notification.mapper;

import org.mapstruct.Mapper;

import com.livestream.notification.dto.request.NotificationRequest;
import com.livestream.notification.dto.response.NotificationResponse;
import com.livestream.notification.entity.Notification;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    Notification toNotification(NotificationRequest request);

    NotificationResponse toNotificationResponse(Notification notification);
}
