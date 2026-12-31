package com.dramatime.backend.watchlist;

import com.dramatime.backend.auth.CustomUserDetailsService;
import com.dramatime.backend.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.mockito.junit.jupiter.MockitoExtension;

import com.dramatime.backend.watchlist.dto.WatchlistResponse;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

@WebMvcTest(WatchlistController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class WatchlistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WatchlistService watchlistService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void getMyWatchlist_shouldReturnWatchlist() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        WatchlistResponse response = new WatchlistResponse(
                UUID.randomUUID(),
                productionId,
                "Test Series",
                OffsetDateTime.now()
        );

        when(watchlistService.getUserIdByUsername("testuser"))
                .thenReturn(userId);

        when(watchlistService.getUserWatchlist(userId))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/watchlist")
                        .principal(
                                UsernamePasswordAuthenticationToken.authenticated(
                                        "testuser",
                                        "password",
                                        List.of()
                                )
                        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productionId")
                        .value(productionId.toString()))
                .andExpect(jsonPath("$[0].productionTitle")
                        .value("Test Series"));

        verify(watchlistService).getUserIdByUsername("testuser");
        verify(watchlistService).getUserWatchlist(userId);
    }

    @Test
    void addToMyWatchlist_shouldReturnCreated() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        WatchlistResponse response = new WatchlistResponse(
                UUID.randomUUID(),
                productionId,
                "Test Series",
                OffsetDateTime.now()
        );

        when(watchlistService.getUserIdByUsername("testuser"))
                .thenReturn(userId);

        when(watchlistService.addToWatchlist(userId, productionId))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/watchlist/{productionId}", productionId)
                        .principal(
                                UsernamePasswordAuthenticationToken.authenticated(
                                        "testuser",
                                        "password",
                                        List.of()
                                )
                        ))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productionId")
                        .value(productionId.toString()))
                .andExpect(jsonPath("$.productionTitle")
                        .value("Test Series"));

        verify(watchlistService).addToWatchlist(userId, productionId);
    }

    @Test
    void removeFromMyWatchlist_shouldReturnNoContent() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(watchlistService.getUserIdByUsername("testuser"))
                .thenReturn(userId);

        doNothing().when(watchlistService)
                .removeFromWatchlist(userId, productionId);

        mockMvc.perform(delete(
                        "/api/v1/watchlist/{productionId}",
                        productionId
                ).principal(
                        UsernamePasswordAuthenticationToken.authenticated(
                                "testuser",
                                "password",
                                List.of()
                        )
                ))
                .andExpect(status().isNoContent());

        verify(watchlistService)
                .removeFromWatchlist(userId, productionId);
    }
}