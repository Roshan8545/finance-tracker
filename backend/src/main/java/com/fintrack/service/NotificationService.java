package com.fintrack.service;

import com.fintrack.dto.response.NotificationResponse;
import com.fintrack.dto.response.UnreadNotificationCountResponse;
import com.fintrack.entity.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface NotificationService {

    Page<NotificationResponse> getNotifications(UUID userId, Boolean isRead, Pageable pageable);

    UnreadNotificationCountResponse getUnreadCount(UUID userId);

    NotificationResponse markAsRead(UUID userId, UUID notificationId);

    NotificationResponse markAsUnread(UUID userId, UUID notificationId);

    void markAllAsRead(UUID userId);

    void deleteNotification(UUID userId, UUID notificationId);

    void clearAllReadNotifications(UUID userId);

    NotificationResponse createNotification(UUID userId, String title, String message, NotificationType type, UUID referenceId);
}
