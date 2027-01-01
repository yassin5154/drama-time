package com.dramatime.backend.notification;

import com.dramatime.backend.notification.dto.NotificationResponse;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class NotificationMapperTest {

    private final NotificationMapper notificationMapper = new NotificationMapper();

    @Test
    void toResponseShouldMapNotificationCorrectly() {
        UUID notificationId = UUID.randomUUID();

        Notification notification = new Notification();
        notification.setType("NEW_EPISODE");
        notification.setTitle("New episode available");
        notification.setMessage("Episode 5 is now available.");

        OffsetDateTime readAt = OffsetDateTime.now();
        notification.setRead(true);
        notification.setReadAt(readAt);

        NotificationResponse response = notificationMapper.toResponse(notification);

        assertNull(response.id());
        assertEquals("NEW_EPISODE", response.type());
        assertEquals("New episode available", response.title());
        assertEquals("Episode 5 is now available.", response.message());
        assertTrue(response.read());
        assertEquals(readAt, response.readAt());
        assertNull(response.createdAt());
    }
}