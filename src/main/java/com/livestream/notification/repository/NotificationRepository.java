package com.livestream.notification.repository;

import com.livestream.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    Page<Notification> findByUserId(int userId, Pageable pageable);

    long countByUserIdAndIsReadFalse(int userId);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("UPDATE Notification n SET n.isRead = true WHERE n.user.id = :userId")
    void markAllAsRead(@org.springframework.data.repository.query.Param("userId") int userId);

    Page<Notification> findByUserIdAndIsRead(int userId, boolean isRead, Pageable pageable);
}
