package com.dramatime.backend.episode;

import com.dramatime.backend.exception.GlobalExceptionHandler;
import com.dramatime.backend.episode.dto.EpisodeResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.dramatime.backend.season.SeasonNotFoundException;
import static org.hamcrest.Matchers.hasSize;

import com.dramatime.backend.episode.dto.CreateEpisodeRequest;
import org.springframework.http.MediaType;

import com.dramatime.backend.episode.dto.UpdateEpisodeRequest;

@WebMvcTest(EpisodeController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class EpisodeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EpisodeService episodeService;

    @Test
    void getEpisodesBySeason_shouldReturnEpisodes() throws Exception {
        UUID seasonId = UUID.randomUUID();

        EpisodeResponse episode1 = new EpisodeResponse(
                UUID.randomUUID(),
                seasonId,
                1,
                "Episode 1",
                "First episode",
                null,
                45,
                null,
                null,
                null
        );

        EpisodeResponse episode2 = new EpisodeResponse(
                UUID.randomUUID(),
                seasonId,
                2,
                "Episode 2",
                "Second episode",
                null,
                50,
                null,
                null,
                null
        );

        when(episodeService.getEpisodesBySeason(seasonId))
                .thenReturn(List.of(episode1, episode2));

        mockMvc.perform(get("/api/v1/seasons/{seasonId}/episodes", seasonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].episodeNumber").value(1))
                .andExpect(jsonPath("$[1].episodeNumber").value(2));

        verify(episodeService).getEpisodesBySeason(seasonId);
    }

    @Test
    void getEpisodesBySeason_shouldReturn404WhenSeasonDoesNotExist() throws Exception {
        UUID seasonId = UUID.randomUUID();

        when(episodeService.getEpisodesBySeason(seasonId))
                .thenThrow(new SeasonNotFoundException(seasonId));

        mockMvc.perform(get("/api/v1/seasons/{seasonId}/episodes", seasonId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"));

        verify(episodeService).getEpisodesBySeason(seasonId);
    }

    @Test
    void getEpisodeById_shouldReturnEpisode() throws Exception {
        UUID episodeId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        EpisodeResponse response = new EpisodeResponse(
                episodeId,
                seasonId,
                1,
                "Episode 1",
                "First episode",
                null,
                45,
                null,
                null,
                null
        );

        when(episodeService.getEpisodeById(episodeId))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/episodes/{id}", episodeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(episodeId.toString()))
                .andExpect(jsonPath("$.episodeNumber").value(1))
                .andExpect(jsonPath("$.title").value("Episode 1"));

        verify(episodeService).getEpisodeById(episodeId);
    }

    @Test
    void getEpisodeById_shouldReturn404WhenEpisodeDoesNotExist() throws Exception {
        UUID episodeId = UUID.randomUUID();

        when(episodeService.getEpisodeById(episodeId))
                .thenThrow(new EpisodeNotFoundException(episodeId));

        mockMvc.perform(get("/api/v1/episodes/{id}", episodeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Episode not found with id: " + episodeId));

        verify(episodeService).getEpisodeById(episodeId);
    }

    @Test
    void createEpisode_shouldReturn201WhenEpisodeIsCreated() throws Exception {
        UUID seasonId = UUID.randomUUID();
        UUID episodeId = UUID.randomUUID();

        EpisodeResponse response = new EpisodeResponse(
                episodeId,
                seasonId,
                1,
                "Episode 1",
                "First episode",
                null,
                45,
                null,
                null,
                null
        );

        when(episodeService.createEpisode(eq(seasonId), any(CreateEpisodeRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/seasons/{seasonId}/episodes", seasonId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "episodeNumber": 1,
                                "title": "Episode 1",
                                "description": "First episode",
                                "runtimeMinutes": 45
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(episodeId.toString()))
                .andExpect(jsonPath("$.episodeNumber").value(1))
                .andExpect(jsonPath("$.title").value("Episode 1"));

        verify(episodeService).createEpisode(eq(seasonId), any(CreateEpisodeRequest.class));
    }

    @Test
    void createEpisode_shouldReturn400WhenEpisodeNumberIsInvalid() throws Exception {
        UUID seasonId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/seasons/{seasonId}/episodes", seasonId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "episodeNumber": 0,
                                "title": "Episode 1"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Validation failed"));

        verifyNoInteractions(episodeService);
    }

    @Test
    void updateEpisode_shouldReturnUpdatedEpisode() throws Exception {
        UUID episodeId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        EpisodeResponse response = new EpisodeResponse(
                episodeId,
                seasonId,
                2,
                "Updated Episode",
                "Updated description",
                null,
                50,
                null,
                null,
                null
        );

        when(episodeService.updateEpisode(
                eq(episodeId),
                any(UpdateEpisodeRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/episodes/{id}", episodeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "episodeNumber": 2,
                                "title": "Updated Episode",
                                "description": "Updated description",
                                "runtimeMinutes": 50
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodeNumber").value(2))
                .andExpect(jsonPath("$.title").value("Updated Episode"))
                .andExpect(jsonPath("$.runtimeMinutes").value(50));

        verify(episodeService).updateEpisode(
                eq(episodeId),
                any(UpdateEpisodeRequest.class)
        );
    }

    @Test
    void updateEpisode_shouldReturn400WhenEpisodeNumberIsInvalid() throws Exception {
        UUID episodeId = UUID.randomUUID();

        mockMvc.perform(put("/api/v1/episodes/{id}", episodeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "episodeNumber": 0
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Validation failed"));

        verifyNoInteractions(episodeService);
    }

    @Test
    void deleteEpisode_shouldReturn204WhenEpisodeIsDeleted() throws Exception {
        UUID episodeId = UUID.randomUUID();

        doNothing().when(episodeService).deleteEpisode(episodeId);

        mockMvc.perform(delete("/api/v1/episodes/{id}", episodeId))
                .andExpect(status().isNoContent());

        verify(episodeService).deleteEpisode(episodeId);
    }

    @Test
    void deleteEpisode_shouldReturn404WhenEpisodeDoesNotExist() throws Exception {
        UUID episodeId = UUID.randomUUID();

        doThrow(new EpisodeNotFoundException(episodeId))
                .when(episodeService).deleteEpisode(episodeId);

        mockMvc.perform(delete("/api/v1/episodes/{id}", episodeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Episode not found with id: " + episodeId));

        verify(episodeService).deleteEpisode(episodeId);
    }

}