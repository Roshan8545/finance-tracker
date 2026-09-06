package com.fintrack.service.impl;

import com.fintrack.dto.response.NotificationResponse;
import com.fintrack.dto.response.UnreadNotificationCountResponse;
import com.fintrack.entity.Notification;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.NotificationType;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.mapper.NotificationMapper;
import com.fintrack.repository.NotificationRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserRepository userRepository,
                                   NotificationMapper notificationMapper) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.notificationMapper = notificationMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(UUID userId, Boolean isRead, Pageable pageable) {
        log.info("Fetching notifications for user {} (isRead filter: {})", userId, isRead);

        Page<Notification> page;
        if (isRead != null) {
            page = notificationRepository.findAllByUserIdAndIsReadOrderByCreatedAtDesc(userId, isRead, pageable);
        } else {
            page = notificationRepository.findAllByUserIdOrderByCreatedAtDesc(userId, pageable);
        }

        return page.map(notificationMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UnreadNotificationCountResponse getUnreadCount(UUID userId) {
        long count = notificationRepository.countByUserIdAndIsReadFalse(userId);
        return new UnreadNotificationCountResponse(count);
    }

    @Override
    public NotificationResponse markAsRead(UUID userId, UUID notificationId) {
        log.info("Marking notification {} as read for user {}", notificationId, userId);

        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        notification.setRead(true);
        Notification updated = notificationRepository.save(notification);
        return notificationMapper.toResponse(updated);
    }

    @Override
    public NotificationResponse markAsUnread(UUID userId, UUID notificationId) {
        log.info("Marking notification {} as unread for user {}", notificationId, userId);

        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        notification.setRead(false);
        Notification updated = notificationRepository.save(notification);
        return notificationMapper.toResponse(updated);
    }

    @Override
    public void markAllAsRead(UUID userId) {
        log.info("Marking all notifications as read for user {}", userId);
        notificationRepository.markAllAsReadByUserId(userId);
    }

    @Override
    public void deleteNotification(UUID userId, UUID notificationId) {
        log.info("Deleting notification {} for user {}", notificationId, userId);

        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        notificationRepository.delete(notification);
    }

    @Override
    public void clearAllReadNotifications(UUID userId) {
        log.info("Clearing all read notifications for user {}", userId);
        notificationRepository.deleteAllReadByUserId(userId);
    }

    @Override
    public NotificationResponse createNotification(UUID userId, String title, String message, NotificationType type, UUID referenceId) {
        log.info("Creating notification '{}' for user {}", title, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .referenceId(referenceId)
                .isRead(false)
                .build();

        Notification saved = notificationRepository.save(notification);
        return notificationMapper.toResponse(saved);
    }
}
