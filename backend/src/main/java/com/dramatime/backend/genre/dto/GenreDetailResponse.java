package com.dramatime.backend.genre.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record GenreDetailResponse(
        UUID id,
        String slug,
        OffsetDateTime createdAt,
        List<GenreTranslationResponse> translations
) {
}