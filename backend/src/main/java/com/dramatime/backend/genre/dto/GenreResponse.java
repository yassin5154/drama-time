package com.dramatime.backend.genre.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GenreResponse(
        UUID id,
        String slug,
        OffsetDateTime createdAt
) {
}