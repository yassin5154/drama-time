package com.dramatime.backend.season;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeasonServiceTest {

    @Mock
    private SeasonRepository seasonRepository;

    @Mock
    private ProductionRepository productionRepository;

    @InjectMocks
    private SeasonService seasonService;

    private Season season;
    private Production production;
    private UUID seasonId;
    private UUID productionId;

    @BeforeEach
    void setUp() {
        seasonId = UUID.randomUUID();
        productionId = UUID.randomUUID();

        production = mock(Production.class);

        season = new Season();
        ReflectionTestUtils.setField(season, "id", seasonId);
        season.setProduction(production);
        season.setSeasonNumber(1);
        season.setName("Season 1");
    }

    @Test
    void getSeasonsByProductionShouldReturnSeasons() {
        when(production.getId()).thenReturn(productionId);
        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(seasonRepository.findByProductionIdOrderBySeasonNumberAsc(productionId))
                .thenReturn(List.of(season));

        var result = seasonService.getSeasonsByProduction(productionId);

        assertEquals(1, result.size());
        assertEquals(seasonId, result.get(0).id());
        assertEquals(productionId, result.get(0).productionId());
        assertEquals(1, result.get(0).seasonNumber());
        assertEquals("Season 1", result.get(0).name());

        verify(productionRepository).existsById(productionId);
        verify(seasonRepository)
                .findByProductionIdOrderBySeasonNumberAsc(productionId);
    }

    @Test
    void getSeasonsByProductionShouldThrowWhenProductionNotFound() {
        when(productionRepository.existsById(productionId))
                .thenReturn(false);

        assertThrows(
                com.dramatime.backend.production.ProductionNotFoundException.class,
                () -> seasonService.getSeasonsByProduction(productionId)
        );

        verify(productionRepository).existsById(productionId);
        verify(seasonRepository, never())
                .findByProductionIdOrderBySeasonNumberAsc(any());
    }

    @Test
    void getSeasonByIdShouldReturnSeason() {
        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.of(season));

        when(production.getId()).thenReturn(productionId);

        var result = seasonService.getSeasonById(seasonId);

        assertEquals(seasonId, result.id());
        assertEquals(productionId, result.productionId());
        assertEquals(1, result.seasonNumber());
        assertEquals("Season 1", result.name());

        verify(seasonRepository).findById(seasonId);
    }

    @Test
    void getSeasonByIdShouldThrowWhenSeasonNotFound() {
        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                SeasonNotFoundException.class,
                () -> seasonService.getSeasonById(seasonId)
        );

        verify(seasonRepository).findById(seasonId);
    }

    @Test
    void createSeasonShouldSaveAndReturnSeason() {
        var request = new com.dramatime.backend.season.dto.CreateSeasonRequest(
                1,
                "Season 1",
                "First season",
                java.time.LocalDate.of(2026, 1, 1),
                java.time.LocalDate.of(2026, 6, 1),
                "https://example.com/poster.jpg"
        );

        when(productionRepository.findById(productionId))
                .thenReturn(java.util.Optional.of(production));

        when(seasonRepository.existsByProductionIdAndSeasonNumber(productionId, 1))
                .thenReturn(false);

        when(production.getId()).thenReturn(productionId);

        when(seasonRepository.saveAndFlush(any(Season.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = seasonService.createSeason(productionId, request);

        assertEquals(productionId, result.productionId());
        assertEquals(1, result.seasonNumber());
        assertEquals("Season 1", result.name());
        assertEquals("First season", result.description());

        verify(seasonRepository).saveAndFlush(any(Season.class));
    }

    @Test
    void createSeasonShouldThrowWhenProductionNotFound() {
        var request = new com.dramatime.backend.season.dto.CreateSeasonRequest(
                1,
                "Season 1",
                null,
                null,
                null,
                null
        );

        when(productionRepository.findById(productionId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                com.dramatime.backend.production.ProductionNotFoundException.class,
                () -> seasonService.createSeason(productionId, request)
        );

        verify(seasonRepository, never()).saveAndFlush(any(Season.class));
    }

    @Test
    void createSeasonShouldThrowWhenSeasonNumberAlreadyExists() {
        var request = new com.dramatime.backend.season.dto.CreateSeasonRequest(
                1,
                "Season 1",
                null,
                null,
                null,
                null
        );

        when(productionRepository.findById(productionId))
                .thenReturn(java.util.Optional.of(production));

        when(seasonRepository.existsByProductionIdAndSeasonNumber(productionId, 1))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> seasonService.createSeason(productionId, request)
        );

        verify(seasonRepository, never()).saveAndFlush(any(Season.class));
    }

    @Test
    void createSeasonShouldThrowWhenEndDateIsBeforeReleaseDate() {
        var request = new com.dramatime.backend.season.dto.CreateSeasonRequest(
                1,
                "Season 1",
                null,
                java.time.LocalDate.of(2026, 6, 1),
                java.time.LocalDate.of(2026, 1, 1),
                null
        );

        when(productionRepository.findById(productionId))
                .thenReturn(java.util.Optional.of(production));

        assertThrows(
                IllegalArgumentException.class,
                () -> seasonService.createSeason(productionId, request)
        );

        verify(seasonRepository, never()).saveAndFlush(any(Season.class));
    }

    @Test
    void updateSeasonShouldUpdateAndReturnSeason() {
        var request = new com.dramatime.backend.season.dto.UpdateSeasonRequest(
                2,
                "Season 2",
                "Updated description",
                java.time.LocalDate.of(2026, 7, 1),
                java.time.LocalDate.of(2026, 12, 1),
                "https://example.com/updated-poster.jpg"
        );

        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.of(season));

        when(seasonRepository.findByProductionIdAndSeasonNumber(productionId, 2))
                .thenReturn(java.util.Optional.empty());

        when(production.getId()).thenReturn(productionId);

        when(seasonRepository.saveAndFlush(season))
                .thenReturn(season);

        var result = seasonService.updateSeason(seasonId, request);

        assertEquals(2, result.seasonNumber());
        assertEquals("Season 2", result.name());
        assertEquals("Updated description", result.description());
        assertEquals(java.time.LocalDate.of(2026, 7, 1), result.releaseDate());
        assertEquals(java.time.LocalDate.of(2026, 12, 1), result.endDate());

        verify(seasonRepository).saveAndFlush(season);
    }

    @Test
    void updateSeasonShouldThrowWhenSeasonNotFound() {
        var request = new com.dramatime.backend.season.dto.UpdateSeasonRequest(
                2,
                "Season 2",
                null,
                null,
                null,
                null
        );

        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                SeasonNotFoundException.class,
                () -> seasonService.updateSeason(seasonId, request)
        );

        verify(seasonRepository, never()).saveAndFlush(any(Season.class));
    }

    @Test
    void updateSeasonShouldThrowWhenNewSeasonNumberAlreadyExists() {
        when(production.getId()).thenReturn(productionId);
        var request = new com.dramatime.backend.season.dto.UpdateSeasonRequest(
                2,
                "Season 2",
                null,
                null,
                null,
                null
        );

        Season existingSeason = new Season();
        ReflectionTestUtils.setField(existingSeason, "id", UUID.randomUUID());

        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.of(season));

        when(seasonRepository.findByProductionIdAndSeasonNumber(productionId, 2))
                .thenReturn(java.util.Optional.of(existingSeason));

        assertThrows(
                IllegalArgumentException.class,
                () -> seasonService.updateSeason(seasonId, request)
        );

        verify(seasonRepository, never()).saveAndFlush(any(Season.class));
    }

    @Test
    void updateSeasonShouldThrowWhenEndDateIsBeforeReleaseDate() {
        var request = new com.dramatime.backend.season.dto.UpdateSeasonRequest(
                null,
                null,
                null,
                java.time.LocalDate.of(2026, 6, 1),
                java.time.LocalDate.of(2026, 1, 1),
                null
        );

        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.of(season));

        assertThrows(
                IllegalArgumentException.class,
                () -> seasonService.updateSeason(seasonId, request)
        );

        verify(seasonRepository, never()).saveAndFlush(any(Season.class));
    }

    @Test
    void deleteSeasonShouldDeleteSeason() {
        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.of(season));

        seasonService.deleteSeason(seasonId);

        verify(seasonRepository).findById(seasonId);
        verify(seasonRepository).delete(season);
    }

    @Test
    void deleteSeasonShouldThrowWhenSeasonNotFound() {
        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                SeasonNotFoundException.class,
                () -> seasonService.deleteSeason(seasonId)
        );

        verify(seasonRepository, never()).delete(any(Season.class));
    }

    @Test
    void updateSeasonShouldKeepExistingSeasonNumberWhenNotProvided() {
        var request = new com.dramatime.backend.season.dto.UpdateSeasonRequest(
                null,
                "Updated Season",
                null,
                null,
                null,
                null
        );

        when(seasonRepository.findById(seasonId))
                .thenReturn(java.util.Optional.of(season));

        when(production.getId()).thenReturn(productionId);

        when(seasonRepository.saveAndFlush(season))
                .thenReturn(season);

        var result = seasonService.updateSeason(seasonId, request);

        assertEquals(1, result.seasonNumber());
        assertEquals("Updated Season", result.name());

        verify(seasonRepository).saveAndFlush(season);
    }

    @Test
    void getSeasonsByProductionShouldReturnEmptyListWhenNoSeasonsExist() {
        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(seasonRepository.findByProductionIdOrderBySeasonNumberAsc(productionId))
                .thenReturn(java.util.List.of());

        var result = seasonService.getSeasonsByProduction(productionId);

        assertTrue(result.isEmpty());

        verify(seasonRepository)
                .findByProductionIdOrderBySeasonNumberAsc(productionId);
    }
}