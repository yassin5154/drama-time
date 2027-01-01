package com.dramatime.backend.review.dto;

import com.dramatime.backend.review.ReviewStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        UUID productionId,
        String productionTitle,
        BigDecimal score,
        String title,
        String content,
        ReviewStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}