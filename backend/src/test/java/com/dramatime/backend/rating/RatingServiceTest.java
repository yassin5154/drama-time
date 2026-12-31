package com.dramatime.backend.rating;

import com.dramatime.backend.production.ProductionRepository;
import com.dramatime.backend.rating.dto.UpdateRatingRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.rating.dto.CreateRatingRequest;
import com.dramatime.backend.rating.dto.RatingResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private ProductionRepository productionRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void createRatingSuccessfully() {
        UUID productionId = UUID.randomUUID();
        Production production = mock(Production.class);

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(ratingRepository.findByProductionIdAndBroadcastDateAndCategory(
                eq(productionId),
                any(LocalDate.class),
                eq(RatingCategory.TOTAL)
        )).thenReturn(Optional.empty());

        when(ratingRepository.save(any(Rating.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateRatingRequest request = new CreateRatingRequest(
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL,
                new BigDecimal("8.500"),
                new BigDecimal("15.200"),
                1,
                "Official source"
        );

        RatingResponse response = ratingService.createRating(productionId, request);

        assertNotNull(response);
        assertEquals(productionId, response.productionId());
        assertEquals(LocalDate.of(2026, 12, 25), response.broadcastDate());
        assertEquals(RatingCategory.TOTAL, response.category());
        assertEquals(new BigDecimal("8.500"), response.ratingValue());

        verify(ratingRepository).save(any(Rating.class));
    }

    @Test
    void createRatingThrowsExceptionWhenProductionNotFound() {
        UUID productionId = UUID.randomUUID();

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.empty());

        CreateRatingRequest request = new CreateRatingRequest(
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL,
                new BigDecimal("8.500"),
                null,
                null,
                null
        );

        assertThrows(
                com.dramatime.backend.production.ProductionNotFoundException.class,
                () -> ratingService.createRating(productionId, request)
        );

        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void createRatingThrowsExceptionWhenRatingAlreadyExists() {
        UUID productionId = UUID.randomUUID();
        Production production = mock(Production.class);
        Rating existingRating = mock(Rating.class);

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(ratingRepository.findByProductionIdAndBroadcastDateAndCategory(
                productionId,
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL
        )).thenReturn(Optional.of(existingRating));

        CreateRatingRequest request = new CreateRatingRequest(
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL,
                new BigDecimal("8.500"),
                null,
                null,
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ratingService.createRating(productionId, request)
        );

        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void getRatingByIdSuccessfully() {
        UUID ratingId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        Production production = mock(Production.class);
        Rating rating = mock(Rating.class);

        when(ratingRepository.findById(ratingId))
                .thenReturn(Optional.of(rating));

        when(rating.getProduction()).thenReturn(production);
        when(production.getId()).thenReturn(productionId);
        when(rating.getId()).thenReturn(ratingId);
        when(rating.getBroadcastDate()).thenReturn(LocalDate.of(2026, 12, 25));
        when(rating.getCategory()).thenReturn(RatingCategory.TOTAL);
        when(rating.getRatingValue()).thenReturn(new BigDecimal("8.500"));

        RatingResponse response = ratingService.getRatingById(ratingId);

        assertNotNull(response);
        assertEquals(ratingId, response.id());
        assertEquals(productionId, response.productionId());
        assertEquals(RatingCategory.TOTAL, response.category());
        assertEquals(new BigDecimal("8.500"), response.ratingValue());
    }

    @Test
    void getRatingByIdThrowsExceptionWhenNotFound() {
        UUID ratingId = UUID.randomUUID();

        when(ratingRepository.findById(ratingId))
                .thenReturn(Optional.empty());

        assertThrows(
                RatingNotFoundException.class,
                () -> ratingService.getRatingById(ratingId)
        );
    }

    @Test
    void getRatingsByProductionSuccessfully() {
        UUID productionId = UUID.randomUUID();

        Production production = mock(Production.class);
        Rating rating = mock(Rating.class);

        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(ratingRepository.findByProductionIdOrderByBroadcastDateDesc(productionId))
                .thenReturn(java.util.List.of(rating));

        when(rating.getProduction()).thenReturn(production);
        when(production.getId()).thenReturn(productionId);
        when(rating.getId()).thenReturn(UUID.randomUUID());
        when(rating.getBroadcastDate()).thenReturn(LocalDate.of(2026, 12, 25));
        when(rating.getCategory()).thenReturn(RatingCategory.TOTAL);
        when(rating.getRatingValue()).thenReturn(new BigDecimal("8.500"));

        var responses = ratingService.getRatingsByProduction(productionId);

        assertEquals(1, responses.size());
        assertEquals(productionId, responses.get(0).productionId());
        assertEquals(RatingCategory.TOTAL, responses.get(0).category());
    }

    @Test
    void getRatingsByProductionThrowsExceptionWhenProductionNotFound() {
        UUID productionId = UUID.randomUUID();

        when(productionRepository.existsById(productionId))
                .thenReturn(false);

        assertThrows(
                com.dramatime.backend.production.ProductionNotFoundException.class,
                () -> ratingService.getRatingsByProduction(productionId)
        );

        verify(ratingRepository, never())
                .findByProductionIdOrderByBroadcastDateDesc(productionId);
    }

    @Test
    void getRatingsByCategorySuccessfully() {
        UUID productionId = UUID.randomUUID();

        Production production = mock(Production.class);
        Rating rating = mock(Rating.class);

        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(ratingRepository
                .findByProductionIdAndCategoryOrderByBroadcastDateDesc(
                        productionId,
                        RatingCategory.AB
                ))
                .thenReturn(java.util.List.of(rating));

        when(rating.getProduction()).thenReturn(production);
        when(production.getId()).thenReturn(productionId);
        when(rating.getId()).thenReturn(UUID.randomUUID());
        when(rating.getCategory()).thenReturn(RatingCategory.AB);
        when(rating.getBroadcastDate()).thenReturn(LocalDate.of(2026, 12, 25));
        when(rating.getRatingValue()).thenReturn(new BigDecimal("5.250"));

        var responses = ratingService.getRatingsByCategory(
                productionId,
                RatingCategory.AB
        );

        assertEquals(1, responses.size());
        assertEquals(RatingCategory.AB, responses.get(0).category());
        assertEquals(new BigDecimal("5.250"), responses.get(0).ratingValue());
    }

    @Test
    void getRatingsByCategoryThrowsExceptionWhenProductionNotFound() {
        UUID productionId = UUID.randomUUID();

        when(productionRepository.existsById(productionId))
                .thenReturn(false);

        assertThrows(
                com.dramatime.backend.production.ProductionNotFoundException.class,
                () -> ratingService.getRatingsByCategory(
                        productionId,
                        RatingCategory.TOTAL
                )
        );

        verify(ratingRepository, never())
                .findByProductionIdAndCategoryOrderByBroadcastDateDesc(
                        productionId,
                        RatingCategory.TOTAL
                );
    }

    @Test
    void getRatingsByDateSuccessfully() {
        UUID productionId = UUID.randomUUID();
        LocalDate broadcastDate = LocalDate.of(2026, 12, 25);

        Production production = mock(Production.class);
        Rating rating = mock(Rating.class);

        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(ratingRepository.findByProductionIdAndBroadcastDate(
                productionId,
                broadcastDate
        )).thenReturn(java.util.List.of(rating));

        when(rating.getProduction()).thenReturn(production);
        when(production.getId()).thenReturn(productionId);
        when(rating.getId()).thenReturn(UUID.randomUUID());
        when(rating.getBroadcastDate()).thenReturn(broadcastDate);
        when(rating.getCategory()).thenReturn(RatingCategory.TOTAL);
        when(rating.getRatingValue()).thenReturn(new BigDecimal("8.500"));

        var responses = ratingService.getRatingsByDate(productionId, broadcastDate);

        assertEquals(1, responses.size());
        assertEquals(broadcastDate, responses.get(0).broadcastDate());
        assertEquals(RatingCategory.TOTAL, responses.get(0).category());
    }

    @Test
    void getRatingsByDateThrowsExceptionWhenProductionNotFound() {
        UUID productionId = UUID.randomUUID();
        LocalDate broadcastDate = LocalDate.of(2026, 12, 25);

        when(productionRepository.existsById(productionId))
                .thenReturn(false);

        assertThrows(
                com.dramatime.backend.production.ProductionNotFoundException.class,
                () -> ratingService.getRatingsByDate(productionId, broadcastDate)
        );

        verify(ratingRepository, never())
                .findByProductionIdAndBroadcastDate(productionId, broadcastDate);
    }

    @Test
    void getRatingByProductionDateAndCategorySuccessfully() {
        UUID productionId = UUID.randomUUID();
        LocalDate broadcastDate = LocalDate.of(2026, 12, 25);

        Production production = mock(Production.class);
        Rating rating = mock(Rating.class);

        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(ratingRepository.findByProductionIdAndBroadcastDateAndCategory(
                productionId,
                broadcastDate,
                RatingCategory.TOTAL
        )).thenReturn(Optional.of(rating));

        when(rating.getProduction()).thenReturn(production);
        when(production.getId()).thenReturn(productionId);
        when(rating.getId()).thenReturn(UUID.randomUUID());
        when(rating.getBroadcastDate()).thenReturn(broadcastDate);
        when(rating.getCategory()).thenReturn(RatingCategory.TOTAL);
        when(rating.getRatingValue()).thenReturn(new BigDecimal("8.500"));

        RatingResponse response = ratingService.getRatingByProductionDateAndCategory(
                productionId,
                broadcastDate,
                RatingCategory.TOTAL
        );

        assertNotNull(response);
        assertEquals(productionId, response.productionId());
        assertEquals(broadcastDate, response.broadcastDate());
        assertEquals(RatingCategory.TOTAL, response.category());
    }

    @Test
    void getRatingByProductionDateAndCategoryThrowsExceptionWhenProductionNotFound() {
        UUID productionId = UUID.randomUUID();
        LocalDate broadcastDate = LocalDate.of(2026, 12, 25);

        when(productionRepository.existsById(productionId))
                .thenReturn(false);

        assertThrows(
                com.dramatime.backend.production.ProductionNotFoundException.class,
                () -> ratingService.getRatingByProductionDateAndCategory(
                        productionId,
                        broadcastDate,
                        RatingCategory.TOTAL
                )
        );
    }

    @Test
    void getRatingByProductionDateAndCategoryThrowsExceptionWhenRatingNotFound() {
        UUID productionId = UUID.randomUUID();
        LocalDate broadcastDate = LocalDate.of(2026, 12, 25);

        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(ratingRepository.findByProductionIdAndBroadcastDateAndCategory(
                productionId,
                broadcastDate,
                RatingCategory.TOTAL
        )).thenReturn(Optional.empty());

        assertThrows(
                RatingNotFoundException.class,
                () -> ratingService.getRatingByProductionDateAndCategory(
                        productionId,
                        broadcastDate,
                        RatingCategory.TOTAL
                )
        );
    }

    @Test
    void updateRatingSuccessfully() {
        UUID ratingId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        Production production = mock(Production.class);
        Rating rating = mock(Rating.class);

        UpdateRatingRequest request = new UpdateRatingRequest(
                new BigDecimal("9.200"),
                new BigDecimal("12.500"),
                1,
                "Official source"
        );

        when(ratingRepository.findById(ratingId))
                .thenReturn(Optional.of(rating));

        when(rating.getProduction()).thenReturn(production);
        when(production.getId()).thenReturn(productionId);
        when(rating.getId()).thenReturn(ratingId);
        when(rating.getBroadcastDate()).thenReturn(LocalDate.of(2026, 12, 25));
        when(rating.getCategory()).thenReturn(RatingCategory.TOTAL);
        when(rating.getRatingValue()).thenReturn(request.ratingValue());
        when(rating.getShareValue()).thenReturn(request.shareValue());
        when(rating.getWeeklyRank()).thenReturn(request.weeklyRank());
        when(rating.getSource()).thenReturn(request.source());

        when(ratingRepository.save(rating)).thenReturn(rating);

        RatingResponse response = ratingService.updateRating(ratingId, request);

        assertNotNull(response);
        assertEquals(ratingId, response.id());
        assertEquals(productionId, response.productionId());
        assertEquals(new BigDecimal("9.200"), response.ratingValue());

        verify(ratingRepository).save(rating);
    }

    @Test
    void updateRatingThrowsExceptionWhenRatingNotFound() {
        UUID ratingId = UUID.randomUUID();

        UpdateRatingRequest request = new UpdateRatingRequest(
                new BigDecimal("9.200"),
                null,
                null,
                null
        );

        when(ratingRepository.findById(ratingId))
                .thenReturn(Optional.empty());

        assertThrows(
                RatingNotFoundException.class,
                () -> ratingService.updateRating(ratingId, request)
        );

        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void deleteRatingSuccessfully() {
        UUID ratingId = UUID.randomUUID();
        Rating rating = mock(Rating.class);

        when(ratingRepository.findById(ratingId))
                .thenReturn(Optional.of(rating));

        ratingService.deleteRating(ratingId);

        verify(ratingRepository).delete(rating);
    }

    @Test
    void deleteRatingThrowsExceptionWhenRatingNotFound() {
        UUID ratingId = UUID.randomUUID();

        when(ratingRepository.findById(ratingId))
                .thenReturn(Optional.empty());

        assertThrows(
                RatingNotFoundException.class,
                () -> ratingService.deleteRating(ratingId)
        );

        verify(ratingRepository, never()).delete(any(Rating.class));
    }

    @Test
    void getRatingsByBroadcastDateSuccessfully() {
        LocalDate broadcastDate = LocalDate.of(2026, 12, 25);

        Production production = mock(Production.class);
        Rating rating = mock(Rating.class);

        when(ratingRepository.findByBroadcastDateOrderByRatingValueDesc(broadcastDate))
                .thenReturn(java.util.List.of(rating));

        when(rating.getProduction()).thenReturn(production);
        when(production.getId()).thenReturn(UUID.randomUUID());
        when(rating.getId()).thenReturn(UUID.randomUUID());
        when(rating.getBroadcastDate()).thenReturn(broadcastDate);
        when(rating.getCategory()).thenReturn(RatingCategory.TOTAL);
        when(rating.getRatingValue()).thenReturn(new BigDecimal("8.500"));

        var responses = ratingService.getRatingsByBroadcastDate(broadcastDate);

        assertEquals(1, responses.size());
        assertEquals(broadcastDate, responses.get(0).broadcastDate());
        assertEquals(new BigDecimal("8.500"), responses.get(0).ratingValue());

        verify(ratingRepository)
                .findByBroadcastDateOrderByRatingValueDesc(broadcastDate);
    }
}