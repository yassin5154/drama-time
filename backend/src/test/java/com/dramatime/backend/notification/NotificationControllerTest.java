package com.dramatime.backend.notification;

import com.dramatime.backend.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.*;

import com.dramatime.backend.notification.dto.NotificationResponse;
import org.springframework.http.MediaType;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

@WebMvcTest(NotificationController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationService notificationService;

    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        when(notificationService.getUserIdByUsername("testuser"))
                .thenReturn(userId);
    }

    @Test
    void getMyNotificationsShouldReturnNotifications() throws Exception {
        NotificationResponse response = new NotificationResponse(
                UUID.randomUUID(),
                "NEW_EPISODE",
                "New episode available",
                "Episode 5 is now available.",
                false,
                null,
                null
        );

        when(notificationService.getUserNotifications(userId))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/notifications")
                        .principal(() -> "testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("NEW_EPISODE"))
                .andExpect(jsonPath("$[0].title").value("New episode available"))
                .andExpect(jsonPath("$[0].read").value(false));

        verify(notificationService).getUserNotifications(userId);
    }

    @Test
    void getMyUnreadNotificationsShouldReturnUnreadNotifications() throws Exception {
        NotificationResponse response = new NotificationResponse(
                UUID.randomUUID(),
                "NEW_EPISODE",
                "New episode available",
                "Episode 5 is now available.",
                false,
                null,
                null
        );

        when(notificationService.getUnreadNotifications(userId))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/notifications/unread")
                        .principal(() -> "testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].read").value(false));

        verify(notificationService).getUnreadNotifications(userId);
    }

    @Test
    void getMyUnreadCountShouldReturnCount() throws Exception {
        when(notificationService.getUnreadCount(userId))
                .thenReturn(5L);

        mockMvc.perform(get("/api/v1/notifications/unread/count")
                        .principal(() -> "testuser"))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));

        verify(notificationService).getUnreadCount(userId);
    }

    @Test
    void markAsReadShouldReturnUpdatedNotification() throws Exception {
        UUID notificationId = UUID.randomUUID();

        NotificationResponse response = new NotificationResponse(
                notificationId,
                "NEW_EPISODE",
                "New episode available",
                "Episode 5 is now available.",
                true,
                null,
                null
        );

        when(notificationService.markAsRead(notificationId, userId))
                .thenReturn(response);

        mockMvc.perform(MockMvcRequestBuilders.patch(
                        "/api/v1/notifications/{notificationId}/read",
                        notificationId
                ).principal(() -> "testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(notificationId.toString()))
                .andExpect(jsonPath("$.read").value(true));

        verify(notificationService).markAsRead(notificationId, userId);
    }

    @Test
    void markAllAsReadShouldReturnNoContent() throws Exception {
        doNothing().when(notificationService).markAllAsRead(userId);

        mockMvc.perform(patch("/api/v1/notifications/read-all")
                        .principal(() -> "testuser"))
                .andExpect(status().isNoContent());

        verify(notificationService).markAllAsRead(userId);
    }

    @Test
    void deleteNotificationShouldReturnNoContent() throws Exception {
        UUID notificationId = UUID.randomUUID();

        doNothing().when(notificationService)
                .deleteNotification(notificationId, userId);

        mockMvc.perform(delete("/api/v1/notifications/{notificationId}", notificationId)
                        .principal(() -> "testuser"))
                .andExpect(status().isNoContent());

        verify(notificationService).deleteNotification(notificationId, userId);
    }
}