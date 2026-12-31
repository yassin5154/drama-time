
package com.dramatime.backend.news.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NewsTranslationResponse(
        UUID id,
        UUID newsId,
        String languageCode,
        String title,
        String slug,
        String excerpt,
        String content,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
