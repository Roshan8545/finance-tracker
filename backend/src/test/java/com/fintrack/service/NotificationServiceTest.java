package com.fintrack.service;

import com.fintrack.dto.response.NotificationResponse;
import com.fintrack.dto.response.UnreadNotificationCountResponse;
import com.fintrack.entity.Notification;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.NotificationType;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.mapper.NotificationMapper;
import com.fintrack.repository.NotificationRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationService Inbox & Badge Tests")
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    private final NotificationMapper notificationMapper = new NotificationMapper();

    private NotificationServiceImpl notificationService;

    private User user;
    private UUID userId;
    private Notification notification;
    private UUID notificationId;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationServiceImpl(
                notificationRepository,
                userRepository,
                notificationMapper
        );

        userId = UUID.randomUUID();
        user = User.builder()
                .email("inbox@fintrack.com")
                .fullName("Inbox User")
                .build();
        user.setId(userId);

        notificationId = UUID.randomUUID();
        notification = Notification.builder()
                .user(user)
                .title("Budget Exceeded")
                .message("Groceries exceeded by $25.00")
                .type(NotificationType.BUDGET_EXCEEDED)
                .isRead(false)
                .build();
        notification.setId(notificationId);
    }

    @Test
    @DisplayName("Get notifications returns paginated responses")
    void getNotifications_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Notification> page = new PageImpl<>(List.of(notification), pageable, 1);

        when(notificationRepository.findAllByUserIdOrderByCreatedAtDesc(userId, pageable)).thenReturn(page);

        Page<NotificationResponse> result = notificationService.getNotifications(userId, null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Budget Exceeded", result.getContent().get(0).getTitle());
        assertFalse(result.getContent().get(0).isRead());
    }

    @Test
    @DisplayName("Get unread count returns current badge count")
    void getUnreadCount_Success() {
        when(notificationRepository.countByUserIdAndIsReadFalse(userId)).thenReturn(5L);

        UnreadNotificationCountResponse response = notificationService.getUnreadCount(userId);

        assertNotNull(response);
        assertEquals(5L, response.getUnreadCount());
    }

    @Test
    @DisplayName("Mark notification as read updates status to true")
    void markAsRead_Success() {
        when(notificationRepository.findByIdAndUserId(notificationId, userId)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        NotificationResponse response = notificationService.markAsRead(userId, notificationId);

        assertNotNull(response);
        assertTrue(response.isRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    @DisplayName("Mark notification as unread updates status to false")
    void markAsUnread_Success() {
        notification.setRead(true);
        when(notificationRepository.findByIdAndUserId(notificationId, userId)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        NotificationResponse response = notificationService.markAsUnread(userId, notificationId);

        assertNotNull(response);
        assertFalse(response.isRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    @DisplayName("Mark all as read executes repository bulk update")
    void markAllAsRead_Success() {
        notificationService.markAllAsRead(userId);
        verify(notificationRepository).markAllAsReadByUserId(userId);
    }

    @Test
    @DisplayName("Delete notification removes notification entity")
    void deleteNotification_Success() {
        when(notificationRepository.findByIdAndUserId(notificationId, userId)).thenReturn(Optional.of(notification));

        notificationService.deleteNotification(userId, notificationId);

        verify(notificationRepository).delete(notification);
    }

    @Test
    @DisplayName("Clear all read notifications executes bulk delete")
    void clearAllReadNotifications_Success() {
        notificationService.clearAllReadNotifications(userId);
        verify(notificationRepository).deleteAllReadByUserId(userId);
    }

    @Test
    @DisplayName("Create notification dispatches new notification record")
    void createNotification_Success() {
        UUID refId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            n.setId(UUID.randomUUID());
            return n;
        });

        NotificationResponse response = notificationService.createNotification(
                userId, "Goal Achieved", "Emergency fund reached 100%", NotificationType.GOAL_REACHED, refId
        );

        assertNotNull(response);
        assertEquals("Goal Achieved", response.getTitle());
        assertEquals(NotificationType.GOAL_REACHED, response.getType());
        assertEquals(refId, response.getReferenceId());
        assertFalse(response.isRead());
    }
}
