
package com.dramatime.backend.production.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ProductionTranslationResponse(
        UUID id,
        UUID productionId,
        String languageCode,
        String title,
        String description,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
