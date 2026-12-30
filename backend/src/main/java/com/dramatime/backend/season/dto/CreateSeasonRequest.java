package com.dramatime.backend.season.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateSeasonRequest(

        @NotNull
        @Positive
        Integer seasonNumber,

        @Size(max = 255)
        String name,

        String description,

        LocalDate releaseDate,

        LocalDate endDate,

        String posterUrl
) {
}