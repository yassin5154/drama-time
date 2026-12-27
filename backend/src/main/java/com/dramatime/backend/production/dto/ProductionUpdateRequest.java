package com.dramatime.backend.production.dto;

import com.dramatime.backend.production.ProductionStatus;
import com.dramatime.backend.production.ProductionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProductionUpdateRequest(

        @NotNull
        ProductionType type,

        @NotNull
        ProductionStatus status,

        @NotBlank
        @Size(max = 255)
        String originalTitle,

        LocalDate releaseDate,

        LocalDate endDate,

        String posterUrl,

        String backdropUrl,

        @Size(max = 10)
        String originalLanguage,

        @Size(min = 2, max = 2)
        String countryCode

) {
}