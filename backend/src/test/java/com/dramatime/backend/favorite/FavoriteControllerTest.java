package com.dramatime.backend.favorite;

import com.dramatime.backend.favorite.dto.FavoriteResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import java.util.Collections;

@WebMvcTest(FavoriteController.class)
@AutoConfigureMockMvc(addFilters = false)
class FavoriteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FavoriteService favoriteService;

    // Tests will go here.
    @Test
    void getFavoritesShouldReturnUserFavorites() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID favoriteId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        FavoriteResponse response = new FavoriteResponse(
                favoriteId,
                productionId,
                "Drama Time Test",
                java.time.OffsetDateTime.now()
        );

        when(favoriteService.getUserIdByUsername("testuser"))
                .thenReturn(userId);

        when(favoriteService.getUserFavorites(userId))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/favorites")
                        .principal(
                                UsernamePasswordAuthenticationToken.authenticated(
                                        "testuser",
                                        "password",
                                        Collections.emptyList()
                                )
                        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(favoriteId.toString()))
                .andExpect(jsonPath("$[0].productionId").value(productionId.toString()))
                .andExpect(jsonPath("$[0].productionTitle").value("Drama Time Test"));

        verify(favoriteService).getUserFavorites(userId);
    }

    @Test
    void addFavoriteShouldReturnCreatedFavorite() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();
        UUID favoriteId = UUID.randomUUID();

        FavoriteResponse response = new FavoriteResponse(
                favoriteId,
                productionId,
                "Drama Time Test",
                java.time.OffsetDateTime.now()
        );

        when(favoriteService.getUserIdByUsername("testuser"))
                .thenReturn(userId);

        when(favoriteService.addFavorite(userId, productionId))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/favorites/" + productionId)
                        .principal(
                                UsernamePasswordAuthenticationToken.authenticated(
                                        "testuser",
                                        "password",
                                        Collections.emptyList()
                                )
                        ))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(favoriteId.toString()))
                .andExpect(jsonPath("$.productionId").value(productionId.toString()))
                .andExpect(jsonPath("$.productionTitle").value("Drama Time Test"));

        verify(favoriteService).addFavorite(userId, productionId);
    }

    @Test
    void removeFavoriteShouldReturnNoContent() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(favoriteService.getUserIdByUsername("testuser"))
                .thenReturn(userId);

        mockMvc.perform(delete("/api/v1/favorites/" + productionId)
                        .principal(
                                UsernamePasswordAuthenticationToken.authenticated(
                                        "testuser",
                                        "password",
                                        Collections.emptyList()
                                )
                        ))
                .andExpect(status().isNoContent());

        verify(favoriteService).removeFavorite(userId, productionId);
    }
}