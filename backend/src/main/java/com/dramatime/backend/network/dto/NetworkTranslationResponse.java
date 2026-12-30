package com.dramatime.backend.network.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NetworkTranslationResponse(
        UUID id,
        UUID networkId,
        String languageCode,
        String name,
        String description,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}