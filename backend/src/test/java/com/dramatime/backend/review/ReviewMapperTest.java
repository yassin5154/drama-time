package com.dramatime.backend.review;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.review.dto.ReviewResponse;
import com.dramatime.backend.user.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReviewMapperTest {

    private final ReviewMapper reviewMapper = new ReviewMapper();

    @Test
    void toResponseShouldMapReviewCorrectly() {
        UUID reviewId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        Production production = mock(Production.class);
        when(production.getId()).thenReturn(productionId);
        when(production.getOriginalTitle()).thenReturn("Test Production");

        Review review = mock(Review.class);

        OffsetDateTime now = OffsetDateTime.now();

        when(review.getId()).thenReturn(reviewId);
        when(review.getProduction()).thenReturn(production);
        when(review.getScore()).thenReturn(new BigDecimal("8.5"));
        when(review.getTitle()).thenReturn("Excellent");
        when(review.getContent()).thenReturn("Great production");
        when(review.getStatus()).thenReturn(ReviewStatus.PUBLISHED);
        when(review.getCreatedAt()).thenReturn(now);
        when(review.getUpdatedAt()).thenReturn(now);

        ReviewResponse response = reviewMapper.toResponse(review);

        assertEquals(reviewId, response.id());
        assertEquals(productionId, response.productionId());
        assertEquals("Test Production", response.productionTitle());
        assertEquals(new BigDecimal("8.5"), response.score());
        assertEquals("Excellent", response.title());
        assertEquals("Great production", response.content());
        assertEquals(ReviewStatus.PUBLISHED, response.status());
        assertEquals(now, response.createdAt());
        assertEquals(now, response.updatedAt());
    }
}