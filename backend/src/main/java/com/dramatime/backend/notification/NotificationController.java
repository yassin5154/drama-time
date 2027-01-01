package com.dramatime.backend.notification;

import com.dramatime.backend.notification.dto.NotificationResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> getMyNotifications(Principal principal) {
        UUID userId = notificationService.getUserIdByUsername(principal.getName());
        return notificationService.getUserNotifications(userId);
    }

    @GetMapping("/unread")
    public List<NotificationResponse> getMyUnreadNotifications(Principal principal) {
        UUID userId = notificationService.getUserIdByUsername(principal.getName());
        return notificationService.getUnreadNotifications(userId);
    }

    @GetMapping("/unread/count")
    public long getMyUnreadCount(Principal principal) {
        UUID userId = notificationService.getUserIdByUsername(principal.getName());
        return notificationService.getUnreadCount(userId);
    }

    @PatchMapping("/{notificationId}/read")
    public NotificationResponse markAsRead(
            @PathVariable UUID notificationId,
            Principal principal
    ) {
        UUID userId = notificationService.getUserIdByUsername(principal.getName());
        return notificationService.markAsRead(notificationId, userId);
    }

    @PatchMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllAsRead(Principal principal) {
        UUID userId = notificationService.getUserIdByUsername(principal.getName());
        notificationService.markAllAsRead(userId);
    }

    @DeleteMapping("/{notificationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNotification(
            @PathVariable UUID notificationId,
            Principal principal
    ) {
        UUID userId = notificationService.getUserIdByUsername(principal.getName());
        notificationService.deleteNotification(notificationId, userId);
    }
}