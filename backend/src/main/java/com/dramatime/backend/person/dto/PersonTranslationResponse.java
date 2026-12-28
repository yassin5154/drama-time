package com.dramatime.backend.person.dto;

import java.util.UUID;

public record PersonTranslationResponse(
        UUID id,
        String languageCode,
        String name,
        String biography
) {
}