package com.dramatime.backend.rating.dto;

import com.dramatime.backend.rating.RatingCategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RatingResponse(
        UUID id,
        UUID productionId,
        LocalDate broadcastDate,
        RatingCategory category,
        BigDecimal ratingValue,
        BigDecimal shareValue,
        Integer weeklyRank,
        String source,
        OffsetDateTime createdAt
) {}