package com.dramatime.backend.genre.dto;

import java.util.UUID;

public record GenreTranslationResponse(
        UUID id,
        String languageCode,
        String name
) {
}