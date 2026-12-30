package com.dramatime.backend.episode.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateEpisodeRequest(

        @NotNull
        @Positive
        Integer episodeNumber,

        @Size(max = 255)
        String title,

        String description,

        LocalDate airDate,

        @Positive
        Integer runtimeMinutes,

        String thumbnailUrl

) {
}