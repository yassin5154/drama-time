package com.dramatime.backend.season;

import com.dramatime.backend.production.ProductionNotFoundException;
import com.dramatime.backend.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SeasonController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class SeasonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SeasonService seasonService;

    @Test
    void getSeasonsByProductionShouldReturnOk() throws Exception {
        UUID productionId = UUID.randomUUID();

        when(seasonService.getSeasonsByProduction(productionId))
                .thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/v1/productions/{productionId}/seasons", productionId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(seasonService).getSeasonsByProduction(productionId);
    }

    @Test
    void getSeasonByIdShouldReturnSeason() throws Exception {
        UUID seasonId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        var response = new com.dramatime.backend.season.dto.SeasonResponse(
                seasonId,
                productionId,
                1,
                "Season 1",
                "First season",
                java.time.LocalDate.of(2026, 1, 1),
                java.time.LocalDate.of(2026, 6, 1),
                null,
                java.time.OffsetDateTime.now(),
                java.time.OffsetDateTime.now()
        );

        when(seasonService.getSeasonById(seasonId))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/seasons/{id}", seasonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(seasonId.toString()))
                .andExpect(jsonPath("$.productionId").value(productionId.toString()))
                .andExpect(jsonPath("$.seasonNumber").value(1))
                .andExpect(jsonPath("$.name").value("Season 1"));

        verify(seasonService).getSeasonById(seasonId);
    }

    @Test
    void getSeasonByIdShouldReturnNotFoundWhenSeasonDoesNotExist() throws Exception {
        UUID seasonId = UUID.randomUUID();

        when(seasonService.getSeasonById(seasonId))
                .thenThrow(new SeasonNotFoundException(seasonId));

        mockMvc.perform(get("/api/v1/seasons/{id}", seasonId))
                .andExpect(status().isNotFound());

        verify(seasonService).getSeasonById(seasonId);
    }

    @Test
    void createSeasonShouldReturnCreatedSeason() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        var response = new com.dramatime.backend.season.dto.SeasonResponse(
                seasonId,
                productionId,
                1,
                "Season 1",
                "First season",
                java.time.LocalDate.of(2026, 1, 1),
                java.time.LocalDate.of(2026, 6, 1),
                null,
                java.time.OffsetDateTime.now(),
                java.time.OffsetDateTime.now()
        );

        when(seasonService.createSeason(
                eq(productionId),
                any(com.dramatime.backend.season.dto.CreateSeasonRequest.class)
        )).thenReturn(response);

        mockMvc.perform(post("/api/v1/productions/{productionId}/seasons", productionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "seasonNumber": 1,
                                "name": "Season 1",
                                "description": "First season",
                                "releaseDate": "2026-01-01",
                                "endDate": "2026-06-01"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(seasonId.toString()))
                .andExpect(jsonPath("$.productionId").value(productionId.toString()))
                .andExpect(jsonPath("$.seasonNumber").value(1))
                .andExpect(jsonPath("$.name").value("Season 1"));

        verify(seasonService).createSeason(
                eq(productionId),
                any(com.dramatime.backend.season.dto.CreateSeasonRequest.class)
        );
    }

    @Test
    void updateSeasonShouldReturnUpdatedSeason() throws Exception {
        UUID seasonId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        var response = new com.dramatime.backend.season.dto.SeasonResponse(
                seasonId,
                productionId,
                2,
                "Season 2",
                "Updated season",
                null,
                null,
                null,
                java.time.OffsetDateTime.now(),
                java.time.OffsetDateTime.now()
        );

        when(seasonService.updateSeason(
                eq(seasonId),
                any(com.dramatime.backend.season.dto.UpdateSeasonRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/seasons/{id}", seasonId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "seasonNumber": 2,
                                "name": "Season 2",
                                "description": "Updated season"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(seasonId.toString()))
                .andExpect(jsonPath("$.seasonNumber").value(2))
                .andExpect(jsonPath("$.name").value("Season 2"));

        verify(seasonService).updateSeason(
                eq(seasonId),
                any(com.dramatime.backend.season.dto.UpdateSeasonRequest.class)
        );
    }

    @Test
    void deleteSeasonShouldReturnNoContent() throws Exception {
        UUID seasonId = UUID.randomUUID();

        doNothing().when(seasonService).deleteSeason(seasonId);

        mockMvc.perform(delete("/api/v1/seasons/{id}", seasonId))
                .andExpect(status().isNoContent());

        verify(seasonService).deleteSeason(seasonId);
    }

    @Test
    void deleteSeasonShouldReturnNotFoundWhenSeasonDoesNotExist() throws Exception {
        UUID seasonId = UUID.randomUUID();

        doThrow(new SeasonNotFoundException(seasonId))
                .when(seasonService).deleteSeason(seasonId);

        mockMvc.perform(delete("/api/v1/seasons/{id}", seasonId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"));

        verify(seasonService).deleteSeason(seasonId);
    }
}