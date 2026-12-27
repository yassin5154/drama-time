package com.dramatime.backend.production.dto;

import com.dramatime.backend.production.ProductionStatus;
import com.dramatime.backend.production.ProductionType;

import java.time.LocalDate;
import java.util.UUID;

public record ProductionResponse(
        UUID id,
        ProductionType type,
        ProductionStatus status,
        String originalTitle,
        LocalDate releaseDate,
        LocalDate endDate,
        String posterUrl,
        String backdropUrl,
        String originalLanguage,
        String countryCode
) {
}