package com.dramatime.backend.episode;

import com.dramatime.backend.episode.dto.CreateEpisodeRequest;
import com.dramatime.backend.episode.dto.EpisodeResponse;
import com.dramatime.backend.episode.dto.UpdateEpisodeRequest;
import com.dramatime.backend.season.Season;
import com.dramatime.backend.season.SeasonNotFoundException;
import com.dramatime.backend.season.SeasonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EpisodeServiceTest {

    @Mock
    private EpisodeRepository episodeRepository;

    @Mock
    private SeasonRepository seasonRepository;

    @InjectMocks
    private EpisodeService episodeService;

    @Test
    void getEpisodesBySeason_shouldReturnEpisodesOrderedByEpisodeNumber() {
        UUID seasonId = UUID.randomUUID();

        Season season = mock(Season.class);
        when(seasonRepository.existsById(seasonId)).thenReturn(true);

        Episode episode1 = new Episode();
        episode1.setSeason(season);
        episode1.setEpisodeNumber(1);

        Episode episode2 = new Episode();
        episode2.setSeason(season);
        episode2.setEpisodeNumber(2);

        when(season.getId()).thenReturn(seasonId);

        when(episodeRepository.findBySeasonIdOrderByEpisodeNumberAsc(seasonId))
                .thenReturn(List.of(episode1, episode2));

        List<EpisodeResponse> result =
                episodeService.getEpisodesBySeason(seasonId);

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).episodeNumber());
        assertEquals(2, result.get(1).episodeNumber());

        verify(seasonRepository).existsById(seasonId);
        verify(episodeRepository)
                .findBySeasonIdOrderByEpisodeNumberAsc(seasonId);
    }

    @Test
    void getEpisodesBySeason_shouldThrowWhenSeasonDoesNotExist() {
        UUID seasonId = UUID.randomUUID();

        when(seasonRepository.existsById(seasonId)).thenReturn(false);

        assertThrows(
                SeasonNotFoundException.class,
                () -> episodeService.getEpisodesBySeason(seasonId)
        );

        verify(seasonRepository).existsById(seasonId);
        verifyNoInteractions(episodeRepository);
    }

    @Test
    void getEpisodesBySeason_shouldReturnEmptyListWhenSeasonHasNoEpisodes() {
        UUID seasonId = UUID.randomUUID();

        when(seasonRepository.existsById(seasonId)).thenReturn(true);

        when(episodeRepository.findBySeasonIdOrderByEpisodeNumberAsc(seasonId))
                .thenReturn(List.of());

        List<EpisodeResponse> result =
                episodeService.getEpisodesBySeason(seasonId);

        assertTrue(result.isEmpty());

        verify(seasonRepository).existsById(seasonId);
        verify(episodeRepository)
                .findBySeasonIdOrderByEpisodeNumberAsc(seasonId);
    }

    @Test
    void getEpisodeById_shouldReturnEpisodeWhenItExists() {
        UUID episodeId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        Season season = mock(Season.class);
        when(season.getId()).thenReturn(seasonId);

        Episode episode = new Episode();
        episode.setSeason(season);
        episode.setEpisodeNumber(1);
        episode.setTitle("First Episode");

        when(episodeRepository.findById(episodeId))
                .thenReturn(java.util.Optional.of(episode));

        EpisodeResponse result = episodeService.getEpisodeById(episodeId);

        assertEquals(seasonId, result.seasonId());
        assertEquals(1, result.episodeNumber());
        assertEquals("First Episode", result.title());

        verify(episodeRepository).findById(episodeId);
    }

    @Test
    void getEpisodeById_shouldThrowWhenEpisodeDoesNotExist() {
        UUID episodeId = UUID.randomUUID();

        when(episodeRepository.findById(episodeId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                EpisodeNotFoundException.class,
                () -> episodeService.getEpisodeById(episodeId)
        );

        verify(episodeRepository).findById(episodeId);
    }

    @Test
    void createEpisode_shouldCreateEpisodeSuccessfully() {
        UUID seasonId = UUID.randomUUID();

        Season season = mock(Season.class);
        when(season.getId()).thenReturn(seasonId);

        CreateEpisodeRequest request = new CreateEpisodeRequest(
                1,
                "First Episode",
                "Episode description",
                null,
                45,
                null
        );

        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.of(season));

        when(episodeRepository.existsBySeasonIdAndEpisodeNumber(seasonId, 1))
                .thenReturn(false);

        when(episodeRepository.saveAndFlush(any(Episode.class)))
                .thenAnswer(invocation -> {
                    Episode episode = invocation.getArgument(0);
                    return episode;
                });

        EpisodeResponse result = episodeService.createEpisode(seasonId, request);

        assertEquals(seasonId, result.seasonId());
        assertEquals(1, result.episodeNumber());
        assertEquals("First Episode", result.title());
        assertEquals(45, result.runtimeMinutes());

        verify(episodeRepository).saveAndFlush(any(Episode.class));
    }

    @Test
    void createEpisode_shouldThrowWhenSeasonDoesNotExist() {
        UUID seasonId = UUID.randomUUID();

        CreateEpisodeRequest request = new CreateEpisodeRequest(
                1,
                "First Episode",
                null,
                null,
                null,
                null
        );

        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                SeasonNotFoundException.class,
                () -> episodeService.createEpisode(seasonId, request)
        );

        verify(seasonRepository).findById(seasonId);
        verifyNoInteractions(episodeRepository);
    }

    @Test
    void createEpisode_shouldThrowWhenEpisodeNumberAlreadyExists() {
        UUID seasonId = UUID.randomUUID();

        Season season = mock(Season.class);

        CreateEpisodeRequest request = new CreateEpisodeRequest(
                1,
                "First Episode",
                null,
                null,
                null,
                null
        );

        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.of(season));

        when(episodeRepository.existsBySeasonIdAndEpisodeNumber(seasonId, 1))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> episodeService.createEpisode(seasonId, request)
        );

        verify(episodeRepository)
                .existsBySeasonIdAndEpisodeNumber(seasonId, 1);

        verify(episodeRepository, never()).saveAndFlush(any(Episode.class));
    }

    @Test
    void updateEpisode_shouldUpdateEpisodeSuccessfully() {
        UUID episodeId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        Season season = mock(Season.class);
        when(season.getId()).thenReturn(seasonId);

        Episode episode = new Episode();
        episode.setSeason(season);
        episode.setEpisodeNumber(1);
        episode.setTitle("Old Title");

        UpdateEpisodeRequest request = new UpdateEpisodeRequest(
                2,
                "Updated Title",
                "Updated description",
                null,
                50,
                null
        );

        when(episodeRepository.findById(episodeId))
                .thenReturn(java.util.Optional.of(episode));

        when(episodeRepository.existsBySeasonIdAndEpisodeNumber(seasonId, 2))
                .thenReturn(false);

        when(episodeRepository.saveAndFlush(episode))
                .thenReturn(episode);

        EpisodeResponse result = episodeService.updateEpisode(episodeId, request);

        assertEquals(2, result.episodeNumber());
        assertEquals("Updated Title", result.title());
        assertEquals("Updated description", result.description());
        assertEquals(50, result.runtimeMinutes());

        verify(episodeRepository).saveAndFlush(episode);
    }

    @Test
    void updateEpisode_shouldThrowWhenEpisodeDoesNotExist() {
        UUID episodeId = UUID.randomUUID();

        UpdateEpisodeRequest request = new UpdateEpisodeRequest(
                2,
                "Updated Title",
                null,
                null,
                null,
                null
        );

        when(episodeRepository.findById(episodeId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                EpisodeNotFoundException.class,
                () -> episodeService.updateEpisode(episodeId, request)
        );

        verify(episodeRepository).findById(episodeId);
        verify(episodeRepository, never()).saveAndFlush(any(Episode.class));
    }

    @Test
    void updateEpisode_shouldThrowWhenNewEpisodeNumberAlreadyExists() {
        UUID episodeId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        Season season = mock(Season.class);
        when(season.getId()).thenReturn(seasonId);

        Episode episode = new Episode();
        episode.setSeason(season);
        episode.setEpisodeNumber(1);

        UpdateEpisodeRequest request = new UpdateEpisodeRequest(
                2,
                null,
                null,
                null,
                null,
                null
        );

        when(episodeRepository.findById(episodeId))
                .thenReturn(java.util.Optional.of(episode));

        when(episodeRepository.existsBySeasonIdAndEpisodeNumber(seasonId, 2))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> episodeService.updateEpisode(episodeId, request)
        );

        verify(episodeRepository, never()).saveAndFlush(any(Episode.class));
    }

    @Test
    void updateEpisode_shouldPreserveFieldsNotProvidedInRequest() {
        UUID episodeId = UUID.randomUUID();

        Season season = mock(Season.class);

        Episode episode = new Episode();
        episode.setSeason(season);
        episode.setEpisodeNumber(1);
        episode.setTitle("Original Title");
        episode.setDescription("Original Description");
        episode.setRuntimeMinutes(45);

        UpdateEpisodeRequest request = new UpdateEpisodeRequest(
                null,
                "New Title",
                null,
                null,
                null,
                null
        );

        when(episodeRepository.findById(episodeId))
                .thenReturn(java.util.Optional.of(episode));

        when(episodeRepository.saveAndFlush(episode))
                .thenReturn(episode);

        EpisodeResponse result = episodeService.updateEpisode(episodeId, request);

        assertEquals(1, result.episodeNumber());
        assertEquals("New Title", result.title());
        assertEquals("Original Description", result.description());
        assertEquals(45, result.runtimeMinutes());

        verify(episodeRepository).saveAndFlush(episode);
    }

    @Test
    void deleteEpisode_shouldDeleteEpisodeWhenItExists() {
        UUID episodeId = UUID.randomUUID();

        Episode episode = new Episode();

        when(episodeRepository.findById(episodeId))
                .thenReturn(java.util.Optional.of(episode));

        episodeService.deleteEpisode(episodeId);

        verify(episodeRepository).findById(episodeId);
        verify(episodeRepository).delete(episode);
    }

    @Test
    void deleteEpisode_shouldThrowWhenEpisodeDoesNotExist() {
        UUID episodeId = UUID.randomUUID();

        when(episodeRepository.findById(episodeId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                EpisodeNotFoundException.class,
                () -> episodeService.deleteEpisode(episodeId)
        );

        verify(episodeRepository).findById(episodeId);
        verify(episodeRepository, never()).delete(any(Episode.class));
    }
}