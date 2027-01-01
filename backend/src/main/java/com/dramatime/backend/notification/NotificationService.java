package com.dramatime.backend.notification;

import com.dramatime.backend.notification.dto.NotificationResponse;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            NotificationMapper notificationMapper,
            UserRepository userRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.notificationMapper = notificationMapper;
        this.userRepository = userRepository;
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<NotificationResponse> getUserNotifications(UUID userId) {
        return notificationRepository
                .findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<NotificationResponse> getUnreadNotifications(UUID userId) {
        return notificationRepository
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(notificationMapper::toResponse)
                .toList();
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public long getUnreadCount(UUID userId) {
        return notificationRepository.countByUser_IdAndReadFalse(userId);
    }

    public NotificationResponse createNotification(
            UUID userId,
            String type,
            String title,
            String message
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);

        return notificationMapper.toResponse(
                notificationRepository.save(notification)
        );
    }

    public NotificationResponse markAsRead(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository
                .findByIdAndUser_Id(notificationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));

        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(OffsetDateTime.now());
        }

        return notificationMapper.toResponse(
                notificationRepository.save(notification)
        );
    }

    public void markAllAsRead(UUID userId) {
        List<Notification> notifications = notificationRepository
                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(userId);

        OffsetDateTime now = OffsetDateTime.now();

        notifications.forEach(notification -> {
            notification.setRead(true);
            notification.setReadAt(now);
        });

        notificationRepository.saveAll(notifications);
    }

    public void deleteNotification(UUID notificationId, UUID userId) {
        Notification notification = notificationRepository
                .findByIdAndUser_Id(notificationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));

        notificationRepository.delete(notification);
    }

    public UUID getUserIdByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(User::getId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}