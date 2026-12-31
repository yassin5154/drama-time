package com.dramatime.backend.rating;

import com.dramatime.backend.exception.GlobalExceptionHandler;
import com.dramatime.backend.rating.dto.UpdateRatingRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import com.dramatime.backend.rating.dto.RatingResponse;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.mockito.Mockito.verify;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import com.dramatime.backend.rating.dto.CreateRatingRequest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.mockito.Mockito.never;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;

@WebMvcTest(RatingController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RatingService ratingService;

    @Test
    void getRatingByIdSuccessfully() throws Exception {
        UUID ratingId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        RatingResponse response = new RatingResponse(
                ratingId,
                productionId,
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL,
                new BigDecimal("8.500"),
                new BigDecimal("12.300"),
                1,
                "Official source",
                OffsetDateTime.now()
        );

        when(ratingService.getRatingById(ratingId))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/ratings/{ratingId}", ratingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ratingId.toString()))
                .andExpect(jsonPath("$.productionId").value(productionId.toString()))
                .andExpect(jsonPath("$.category").value("TOTAL"))
                .andExpect(jsonPath("$.ratingValue").value(8.5));
    }

    @Test
    void getRatingByIdReturnsNotFoundWhenRatingDoesNotExist() throws Exception {
        UUID ratingId = UUID.randomUUID();

        when(ratingService.getRatingById(ratingId))
                .thenThrow(new RatingNotFoundException("Rating not found"));

        mockMvc.perform(get("/api/v1/ratings/{ratingId}", ratingId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Rating not found"))
                .andExpect(jsonPath("$.status").value("NOT_FOUND"));

        verify(ratingService).getRatingById(ratingId);
    }

    @Test
    void getRatingsByProductionSuccessfully() throws Exception {
        UUID productionId = UUID.randomUUID();

        RatingResponse response = new RatingResponse(
                UUID.randomUUID(),
                productionId,
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL,
                new BigDecimal("8.500"),
                new BigDecimal("12.300"),
                1,
                "Official source",
                OffsetDateTime.now()
        );

        when(ratingService.getRatingsByProduction(productionId))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/productions/{productionId}/ratings", productionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productionId").value(productionId.toString()))
                .andExpect(jsonPath("$[0].category").value("TOTAL"))
                .andExpect(jsonPath("$[0].ratingValue").value(8.5));
    }

    @Test
    void getRatingsByCategorySuccessfully() throws Exception {
        UUID productionId = UUID.randomUUID();

        RatingResponse response = new RatingResponse(
                UUID.randomUUID(),
                productionId,
                LocalDate.of(2026, 12, 25),
                RatingCategory.AB,
                new BigDecimal("7.800"),
                new BigDecimal("10.200"),
                2,
                "Official source",
                OffsetDateTime.now()
        );

        when(ratingService.getRatingsByCategory(productionId, RatingCategory.AB))
                .thenReturn(List.of(response));

        mockMvc.perform(get(
                        "/api/v1/productions/{productionId}/ratings/category/{category}",
                        productionId,
                        "AB"
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("AB"))
                .andExpect(jsonPath("$[0].ratingValue").value(7.8));
    }

    @Test
    void getRatingsByDateSuccessfully() throws Exception {
        UUID productionId = UUID.randomUUID();
        LocalDate broadcastDate = LocalDate.of(2026, 12, 25);

        RatingResponse response = new RatingResponse(
                UUID.randomUUID(),
                productionId,
                broadcastDate,
                RatingCategory.TOTAL,
                new BigDecimal("8.500"),
                new BigDecimal("12.300"),
                1,
                "Official source",
                OffsetDateTime.now()
        );

        when(ratingService.getRatingsByDate(productionId, broadcastDate))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/productions/{productionId}/ratings/date", productionId)
                        .param("broadcastDate", "2026-12-25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].broadcastDate").value("2026-12-25"))
                .andExpect(jsonPath("$[0].category").value("TOTAL"))
                .andExpect(jsonPath("$[0].ratingValue").value(8.5));
    }

    @Test
    void getRatingByProductionDateAndCategorySuccessfully() throws Exception {
        UUID productionId = UUID.randomUUID();
        LocalDate broadcastDate = LocalDate.of(2026, 12, 25);

        RatingResponse response = new RatingResponse(
                UUID.randomUUID(),
                productionId,
                broadcastDate,
                RatingCategory.TOTAL,
                new BigDecimal("8.500"),
                new BigDecimal("12.300"),
                1,
                "Official source",
                OffsetDateTime.now()
        );

        when(ratingService.getRatingByProductionDateAndCategory(
                productionId, broadcastDate, RatingCategory.TOTAL
        )).thenReturn(response);

        mockMvc.perform(get(
                        "/api/v1/productions/{productionId}/ratings/specific",
                        productionId
                )
                        .param("broadcastDate", "2026-12-25")
                        .param("category", "TOTAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productionId").value(productionId.toString()))
                .andExpect(jsonPath("$.broadcastDate").value("2026-12-25"))
                .andExpect(jsonPath("$.category").value("TOTAL"));
    }

    @Test
    void getRatingsByBroadcastDateSuccessfully() throws Exception {
        UUID productionId = UUID.randomUUID();

        RatingResponse response = new RatingResponse(
                UUID.randomUUID(),
                productionId,
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL,
                new BigDecimal("8.500"),
                new BigDecimal("12.300"),
                1,
                "Official source",
                OffsetDateTime.now()
        );

        when(ratingService.getRatingsByBroadcastDate(LocalDate.of(2026, 12, 25)))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/ratings/leaderboard")
                        .param("broadcastDate", "2026-12-25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productionId").value(productionId.toString()))
                .andExpect(jsonPath("$[0].ratingValue").value(8.5))
                .andExpect(jsonPath("$[0].category").value("TOTAL"));
    }

    @Test
    void updateRatingSuccessfully() throws Exception {
        UUID ratingId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        RatingResponse response = new RatingResponse(
                ratingId,
                productionId,
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL,
                new BigDecimal("9.200"),
                new BigDecimal("12.500"),
                1,
                "Official source",
                OffsetDateTime.now()
        );

        when(ratingService.updateRating(
                ratingId,
                new UpdateRatingRequest(
                        new BigDecimal("9.200"),
                        new BigDecimal("12.500"),
                        1,
                        "Official source"
                )
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/ratings/{ratingId}", ratingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "ratingValue": 9.200,
                                "shareValue": 12.500,
                                "weeklyRank": 1,
                                "source": "Official source"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ratingId.toString()))
                .andExpect(jsonPath("$.ratingValue").value(9.2))
                .andExpect(jsonPath("$.weeklyRank").value(1));
    }

    @Test
    void deleteRatingSuccessfully() throws Exception {
        UUID ratingId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/ratings/{ratingId}", ratingId))
                .andExpect(status().isNoContent());

        verify(ratingService).deleteRating(ratingId);
    }

    @Test
    void createRatingSuccessfully() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID ratingId = UUID.randomUUID();

        RatingResponse response = new RatingResponse(
                ratingId,
                productionId,
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL,
                new BigDecimal("8.500"),
                new BigDecimal("12.300"),
                1,
                "Official source",
                OffsetDateTime.now()
        );

        when(ratingService.createRating(
                org.mockito.ArgumentMatchers.eq(productionId),
                org.mockito.ArgumentMatchers.any(CreateRatingRequest.class)
        )).thenReturn(response);

        mockMvc.perform(post("/api/v1/productions/{productionId}/ratings", productionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "broadcastDate": "2026-12-25",
                                "category": "TOTAL",
                                "ratingValue": 8.500,
                                "shareValue": 12.300,
                                "weeklyRank": 1,
                                "source": "Official source"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ratingId.toString()))
                .andExpect(jsonPath("$.productionId").value(productionId.toString()))
                .andExpect(jsonPath("$.category").value("TOTAL"))
                .andExpect(jsonPath("$.ratingValue").value(8.5));
    }

    @Test
    void createRatingReturnsBadRequestWhenRequiredFieldsAreMissing() throws Exception {
        UUID productionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/productions/{productionId}/ratings", productionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "broadcastDate": "2026-12-25"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(ratingService, never()).createRating(
                org.mockito.ArgumentMatchers.eq(productionId),
                org.mockito.ArgumentMatchers.any(CreateRatingRequest.class)
        );
    }

    @Test
    void updateRatingReturnsNotFoundWhenRatingDoesNotExist() throws Exception {
        UUID ratingId = UUID.randomUUID();

        when(ratingService.updateRating(
                org.mockito.ArgumentMatchers.eq(ratingId),
                org.mockito.ArgumentMatchers.any(UpdateRatingRequest.class)
        )).thenThrow(new RatingNotFoundException("Rating not found"));

        mockMvc.perform(put("/api/v1/ratings/{ratingId}", ratingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "ratingValue": 9.200
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Rating not found"))
                .andExpect(jsonPath("$.status").value("NOT_FOUND"));
    }

    @Test
    void deleteRatingReturnsNotFoundWhenRatingDoesNotExist() throws Exception {
        UUID ratingId = UUID.randomUUID();

        org.mockito.Mockito.doThrow(
                new RatingNotFoundException("Rating not found")
        ).when(ratingService).deleteRating(ratingId);

        mockMvc.perform(delete("/api/v1/ratings/{ratingId}", ratingId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Rating not found"))
                .andExpect(jsonPath("$.status").value("NOT_FOUND"));

        verify(ratingService).deleteRating(ratingId);
    }

    @Test
    void createRatingReturnsNotFoundWhenProductionDoesNotExist() throws Exception {
        UUID productionId = UUID.randomUUID();

        when(ratingService.createRating(
                org.mockito.ArgumentMatchers.eq(productionId),
                org.mockito.ArgumentMatchers.any(CreateRatingRequest.class)
        )).thenThrow(
                new com.dramatime.backend.production.ProductionNotFoundException(
                        "Production not found"
                )
        );

        mockMvc.perform(post("/api/v1/productions/{productionId}/ratings", productionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "broadcastDate": "2026-12-25",
                                "category": "TOTAL",
                                "ratingValue": 8.500
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Production not found"));
    }

    @Test
    void getRatingsByProductionReturnsNotFoundWhenProductionDoesNotExist() throws Exception {
        UUID productionId = UUID.randomUUID();

        when(ratingService.getRatingsByProduction(productionId))
                .thenThrow(
                        new com.dramatime.backend.production.ProductionNotFoundException(
                                "Production not found"
                        )
                );

        mockMvc.perform(get("/api/v1/productions/{productionId}/ratings", productionId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Production not found"));
    }

    @Test
    void getRatingsByCategoryReturnsNotFoundWhenProductionDoesNotExist() throws Exception {
        UUID productionId = UUID.randomUUID();

        when(ratingService.getRatingsByCategory(productionId, RatingCategory.AB))
                .thenThrow(
                        new com.dramatime.backend.production.ProductionNotFoundException(
                                "Production not found"
                        )
                );

        mockMvc.perform(get(
                        "/api/v1/productions/{productionId}/ratings/category/{category}",
                        productionId,
                        "AB"
                ))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Production not found"));
    }

    @Test
    void getRatingsByDateReturnsNotFoundWhenProductionDoesNotExist() throws Exception {
        UUID productionId = UUID.randomUUID();

        when(ratingService.getRatingsByDate(
                productionId,
                LocalDate.of(2026, 12, 25)
        )).thenThrow(
                new com.dramatime.backend.production.ProductionNotFoundException(
                        "Production not found"
                )
        );

        mockMvc.perform(get("/api/v1/productions/{productionId}/ratings/date", productionId)
                        .param("broadcastDate", "2026-12-25"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Production not found"));
    }

    @Test
    void getRatingByProductionDateAndCategoryReturnsNotFoundWhenProductionDoesNotExist() throws Exception {
        UUID productionId = UUID.randomUUID();

        when(ratingService.getRatingByProductionDateAndCategory(
                productionId,
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL
        )).thenThrow(
                new com.dramatime.backend.production.ProductionNotFoundException(
                        "Production not found"
                )
        );

        mockMvc.perform(get(
                        "/api/v1/productions/{productionId}/ratings/specific",
                        productionId
                )
                        .param("broadcastDate", "2026-12-25")
                        .param("category", "TOTAL"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Production not found"));
    }

    @Test
    void getRatingByProductionDateAndCategoryReturnsNotFoundWhenRatingDoesNotExist() throws Exception {
        UUID productionId = UUID.randomUUID();

        when(ratingService.getRatingByProductionDateAndCategory(
                productionId,
                LocalDate.of(2026, 12, 25),
                RatingCategory.TOTAL
        )).thenThrow(new RatingNotFoundException("Rating not found"));

        mockMvc.perform(get(
                        "/api/v1/productions/{productionId}/ratings/specific",
                        productionId
                )
                        .param("broadcastDate", "2026-12-25")
                        .param("category", "TOTAL"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Rating not found"))
                .andExpect(jsonPath("$.status").value("NOT_FOUND"));
    }

    @Test
    void getRatingsByBroadcastDateReturnsBadRequestWhenDateIsInvalid() throws Exception {
        mockMvc.perform(get("/api/v1/ratings/leaderboard")
                        .param("broadcastDate", "invalid-date"))
                .andExpect(status().isBadRequest());

        verify(ratingService, never())
                .getRatingsByBroadcastDate(any(LocalDate.class));
    }

    @Test
    void getRatingsByCategoryReturnsBadRequestWhenCategoryIsInvalid() throws Exception {
        UUID productionId = UUID.randomUUID();

        mockMvc.perform(get(
                        "/api/v1/productions/{productionId}/ratings/category/{category}",
                        productionId,
                        "INVALID"
                ))
                .andExpect(status().isBadRequest());

        verify(ratingService, never())
                .getRatingsByCategory(any(UUID.class), any(RatingCategory.class));
    }

    @Test
    void createRatingReturnsBadRequestWhenRatingValueIsNegative() throws Exception {
        UUID productionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/productions/{productionId}/ratings", productionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "broadcastDate": "2026-12-25",
                                "category": "TOTAL",
                                "ratingValue": -1.500
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(ratingService, never()).createRating(
                org.mockito.ArgumentMatchers.eq(productionId),
                org.mockito.ArgumentMatchers.any(CreateRatingRequest.class)
        );
    }

    @Test
    void createRatingReturnsBadRequestWhenShareValueIsNegative() throws Exception {
        UUID productionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/productions/{productionId}/ratings", productionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "broadcastDate": "2026-12-25",
                                "category": "TOTAL",
                                "ratingValue": 8.500,
                                "shareValue": -2.000
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(ratingService, never()).createRating(
                org.mockito.ArgumentMatchers.eq(productionId),
                org.mockito.ArgumentMatchers.any(CreateRatingRequest.class)
        );
    }

    @Test
    void createRatingReturnsBadRequestWhenWeeklyRankIsNotPositive() throws Exception {
        UUID productionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/productions/{productionId}/ratings", productionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "broadcastDate": "2026-12-25",
                                "category": "TOTAL",
                                "ratingValue": 8.500,
                                "weeklyRank": 0
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(ratingService, never()).createRating(
                org.mockito.ArgumentMatchers.eq(productionId),
                org.mockito.ArgumentMatchers.any(CreateRatingRequest.class)
        );
    }

    @Test
    void createRatingReturnsBadRequestWhenCategoryIsMissing() throws Exception {
        UUID productionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/productions/{productionId}/ratings", productionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "broadcastDate": "2026-12-25",
                                "ratingValue": 8.500
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(ratingService, never()).createRating(
                org.mockito.ArgumentMatchers.eq(productionId),
                org.mockito.ArgumentMatchers.any(CreateRatingRequest.class)
        );
    }

    @Test
    void createRatingReturnsBadRequestWhenRatingValueHasTooManyDecimalPlaces() throws Exception {
        UUID productionId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/productions/{productionId}/ratings", productionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "broadcastDate": "2026-12-25",
                                "category": "TOTAL",
                                "ratingValue": 8.1234
                            }
                            """))
                .andExpect(status().isBadRequest());

        verify(ratingService, never()).createRating(
                org.mockito.ArgumentMatchers.eq(productionId),
                org.mockito.ArgumentMatchers.any(CreateRatingRequest.class)
        );
    }
}