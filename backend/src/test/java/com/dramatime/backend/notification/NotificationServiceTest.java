package com.dramatime.backend.notification;

import com.dramatime.backend.notification.dto.NotificationResponse;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.OffsetDateTime;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    private UUID userId;
    private UUID notificationId;
    private User user;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        notificationId = UUID.randomUUID();
        user = mock(User.class);
    }

    @Test
    void getUserNotificationsShouldReturnUserNotifications() {
        Notification notification = new Notification();
        NotificationResponse response = mock(NotificationResponse.class);

        when(notificationRepository.findByUser_IdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(notification));

        when(notificationMapper.toResponse(notification))
                .thenReturn(response);

        List<NotificationResponse> result =
                notificationService.getUserNotifications(userId);

        assertEquals(1, result.size());
        assertSame(response, result.get(0));

        verify(notificationRepository).findByUser_IdOrderByCreatedAtDesc(userId);
        verify(notificationMapper).toResponse(notification);
    }

    @Test
    void getUnreadNotificationsShouldReturnUnreadNotifications() {
        Notification notification = new Notification();
        NotificationResponse response = mock(NotificationResponse.class);

        when(notificationRepository.findByUser_IdAndReadFalseOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(notification));

        when(notificationMapper.toResponse(notification))
                .thenReturn(response);

        List<NotificationResponse> result =
                notificationService.getUnreadNotifications(userId);

        assertEquals(1, result.size());
        assertSame(response, result.get(0));

        verify(notificationRepository)
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(userId);
        verify(notificationMapper).toResponse(notification);
    }

    @Test
    void getUnreadCountShouldReturnUnreadNotificationCount() {
        when(notificationRepository.countByUser_IdAndReadFalse(userId))
                .thenReturn(5L);

        long result = notificationService.getUnreadCount(userId);

        assertEquals(5L, result);

        verify(notificationRepository).countByUser_IdAndReadFalse(userId);
    }

    @Test
    void createNotificationShouldCreateNotificationSuccessfully() {
        NotificationResponse response = mock(NotificationResponse.class);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(notificationMapper.toResponse(any(Notification.class)))
                .thenReturn(response);

        NotificationResponse result = notificationService.createNotification(
                userId,
                "NEW_EPISODE",
                "New episode available",
                "Episode 5 is now available."
        );

        assertSame(response, result);

        verify(userRepository).findById(userId);
        verify(notificationRepository).save(any(Notification.class));
        verify(notificationMapper).toResponse(any(Notification.class));
    }

    @Test
    void createNotificationShouldThrowExceptionWhenUserDoesNotExist() {
        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.createNotification(
                        userId,
                        "NEW_EPISODE",
                        "New episode available",
                        "Episode 5 is now available."
                )
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).findById(userId);
        verify(notificationRepository, never()).save(any(Notification.class));
        verifyNoInteractions(notificationMapper);
    }

    @Test
    void markAsReadShouldMarkNotificationAsRead() {
        Notification notification = new Notification();
        notification.setRead(false);

        NotificationResponse response = mock(NotificationResponse.class);

        when(notificationRepository.findByIdAndUser_Id(notificationId, userId))
                .thenReturn(Optional.of(notification));

        when(notificationRepository.save(notification))
                .thenReturn(notification);

        when(notificationMapper.toResponse(notification))
                .thenReturn(response);

        NotificationResponse result =
                notificationService.markAsRead(notificationId, userId);

        assertSame(response, result);
        assertTrue(notification.isRead());
        assertNotNull(notification.getReadAt());

        verify(notificationRepository).findByIdAndUser_Id(notificationId, userId);
        verify(notificationRepository).save(notification);
        verify(notificationMapper).toResponse(notification);
    }

    @Test
    void markAsReadShouldThrowExceptionWhenNotificationDoesNotExist() {
        when(notificationRepository.findByIdAndUser_Id(notificationId, userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.markAsRead(notificationId, userId)
        );

        assertEquals("Notification not found", exception.getMessage());

        verify(notificationRepository).findByIdAndUser_Id(notificationId, userId);
        verify(notificationRepository, never()).save(any(Notification.class));
        verifyNoInteractions(notificationMapper);
    }

    @Test
    void markAsReadShouldNotChangeReadAtWhenAlreadyRead() {
        Notification notification = new Notification();
        notification.setRead(true);

        OffsetDateTime originalReadAt = OffsetDateTime.now().minusDays(1);
        notification.setReadAt(originalReadAt);

        NotificationResponse response = mock(NotificationResponse.class);

        when(notificationRepository.findByIdAndUser_Id(notificationId, userId))
                .thenReturn(Optional.of(notification));

        when(notificationRepository.save(notification))
                .thenReturn(notification);

        when(notificationMapper.toResponse(notification))
                .thenReturn(response);

        NotificationResponse result =
                notificationService.markAsRead(notificationId, userId);

        assertSame(response, result);
        assertTrue(notification.isRead());
        assertEquals(originalReadAt, notification.getReadAt());

        verify(notificationRepository).save(notification);
        verify(notificationMapper).toResponse(notification);
    }

    @Test
    void markAllAsReadShouldMarkAllUnreadNotifications() {
        Notification first = new Notification();
        Notification second = new Notification();

        when(notificationRepository.findByUser_IdAndReadFalseOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(first, second));

        notificationService.markAllAsRead(userId);

        assertTrue(first.isRead());
        assertTrue(second.isRead());

        assertNotNull(first.getReadAt());
        assertNotNull(second.getReadAt());

        assertEquals(first.getReadAt(), second.getReadAt());

        verify(notificationRepository)
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(userId);
        verify(notificationRepository).saveAll(List.of(first, second));
    }

    @Test
    void markAllAsReadShouldDoNothingWhenNoUnreadNotificationsExist() {
        when(notificationRepository.findByUser_IdAndReadFalseOrderByCreatedAtDesc(userId))
                .thenReturn(List.of());

        notificationService.markAllAsRead(userId);

        verify(notificationRepository)
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(userId);

        verify(notificationRepository).saveAll(List.of());
    }

    @Test
    void deleteNotificationShouldDeleteExistingNotification() {
        Notification notification = new Notification();

        when(notificationRepository.findByIdAndUser_Id(notificationId, userId))
                .thenReturn(Optional.of(notification));

        notificationService.deleteNotification(notificationId, userId);

        verify(notificationRepository).findByIdAndUser_Id(notificationId, userId);
        verify(notificationRepository).delete(notification);
    }

    @Test
    void deleteNotificationShouldThrowExceptionWhenNotificationDoesNotExist() {
        when(notificationRepository.findByIdAndUser_Id(notificationId, userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.deleteNotification(notificationId, userId)
        );

        assertEquals("Notification not found", exception.getMessage());

        verify(notificationRepository).findByIdAndUser_Id(notificationId, userId);
        verify(notificationRepository, never()).delete(any(Notification.class));
    }

    @Test
    void getUserIdByUsernameShouldReturnUserIdWhenUserExists() {
        String username = "testuser";

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(userId);

        UUID result = notificationService.getUserIdByUsername(username);

        assertEquals(userId, result);

        verify(userRepository).findByUsername(username);
    }

    @Test
    void getUserIdByUsernameShouldThrowExceptionWhenUserDoesNotExist() {
        String username = "unknown";

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> notificationService.getUserIdByUsername(username)
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).findByUsername(username);
    }
}