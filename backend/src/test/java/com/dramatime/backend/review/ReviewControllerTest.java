package com.dramatime.backend.review;

import com.dramatime.backend.review.dto.ReviewRequest;
import com.dramatime.backend.review.dto.ReviewResponse;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ReviewService reviewService;

    private UsernamePasswordAuthenticationToken testPrincipal() {
        return UsernamePasswordAuthenticationToken.authenticated(
                "testuser",
                "password",
                Collections.emptyList()
        );
    }

    @Test
    void getProductionReviewsShouldReturnReviews() throws Exception {
        UUID productionId = UUID.randomUUID();

        when(reviewService.getProductionReviews(productionId))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/productions/{productionId}/reviews", productionId))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(reviewService).getProductionReviews(productionId);
    }

    @Test
    void getMyReviewsShouldReturnUserReviews() throws Exception {
        when(reviewService.getUserIdByUsername("testuser"))
                .thenReturn(UUID.randomUUID());

        when(reviewService.getUserReviews(any(UUID.class)))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/reviews/me")
                        .principal(testPrincipal()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(reviewService).getUserIdByUsername("testuser");
        verify(reviewService).getUserReviews(any(UUID.class));
    }

    @Test
    void getMyReviewForProductionShouldReturnReview() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        ReviewResponse response = new ReviewResponse(
                UUID.randomUUID(),
                productionId,
                "Test Production",
                new BigDecimal("8.5"),
                "Excellent",
                "Great production",
                ReviewStatus.PUBLISHED,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(reviewService.getUserIdByUsername("testuser"))
                .thenReturn(userId);

        when(reviewService.getUserReview(userId, productionId))
                .thenReturn(response);

        mockMvc.perform(get(
                        "/api/v1/reviews/production/{productionId}/me",
                        productionId
                ).principal(testPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productionId").value(productionId.toString()))
                .andExpect(jsonPath("$.score").value(8.5))
                .andExpect(jsonPath("$.title").value("Excellent"));

        verify(reviewService).getUserReview(userId, productionId);
    }

    @Test
    void createReviewShouldReturnCreatedReview() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        ReviewResponse response = new ReviewResponse(
                UUID.randomUUID(),
                productionId,
                "Test Production",
                new BigDecimal("9.0"),
                "Amazing",
                "Really enjoyed it",
                ReviewStatus.PUBLISHED,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        ReviewRequest request = new ReviewRequest(
                new BigDecimal("9.0"),
                "Amazing",
                "Really enjoyed it",
                ReviewStatus.PUBLISHED
        );

        when(reviewService.getUserIdByUsername("testuser"))
                .thenReturn(userId);

        when(reviewService.createReview(
                userId,
                productionId,
                request.score(),
                request.title(),
                request.content(),
                request.status()
        )).thenReturn(response);

        mockMvc.perform(post(
                        "/api/v1/productions/{productionId}/reviews",
                        productionId
                )
                        .principal(testPrincipal())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productionId").value(productionId.toString()))
                .andExpect(jsonPath("$.score").value(9.0))
                .andExpect(jsonPath("$.title").value("Amazing"));

        verify(reviewService).createReview(
                userId,
                productionId,
                request.score(),
                request.title(),
                request.content(),
                request.status()
        );
    }

    @Test
    void updateReviewShouldReturnUpdatedReview() throws Exception {
        UUID reviewId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        ReviewRequest request = new ReviewRequest(
                new BigDecimal("9.5"),
                "Updated review",
                "Updated content",
                ReviewStatus.PUBLISHED
        );

        ReviewResponse response = new ReviewResponse(
                reviewId,
                productionId,
                "Test Production",
                new BigDecimal("9.5"),
                "Updated review",
                "Updated content",
                ReviewStatus.PUBLISHED,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(reviewService.getUserIdByUsername("testuser"))
                .thenReturn(userId);

        when(reviewService.updateReview(
                userId,
                reviewId,
                request.score(),
                request.title(),
                request.content(),
                request.status()
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/reviews/{reviewId}", reviewId)
                        .principal(testPrincipal())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reviewId.toString()))
                .andExpect(jsonPath("$.score").value(9.5))
                .andExpect(jsonPath("$.title").value("Updated review"));

        verify(reviewService).updateReview(
                userId,
                reviewId,
                request.score(),
                request.title(),
                request.content(),
                request.status()
        );
    }

    @Test
    void deleteReviewShouldReturnNoContent() throws Exception {
        UUID reviewId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(reviewService.getUserIdByUsername("testuser"))
                .thenReturn(userId);

        doNothing().when(reviewService).deleteReview(userId, reviewId);

        mockMvc.perform(delete("/api/v1/reviews/{reviewId}", reviewId)
                        .principal(testPrincipal()))
                .andExpect(status().isNoContent());

        verify(reviewService).deleteReview(userId, reviewId);
    }
}