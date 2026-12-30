package com.dramatime.backend.season.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SeasonResponse(
        UUID id,
        UUID productionId,
        Integer seasonNumber,
        String name,
        String description,
        LocalDate releaseDate,
        LocalDate endDate,
        String posterUrl,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}