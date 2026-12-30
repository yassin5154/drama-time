package com.dramatime.backend.episode.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record EpisodeResponse(
        UUID id,
        UUID seasonId,
        Integer episodeNumber,
        String title,
        String description,
        LocalDate airDate,
        Integer runtimeMinutes,
        String thumbnailUrl,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}