
package com.dramatime.backend.news.dto;

import com.dramatime.backend.news.NewsStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NewsResponse(
        UUID id,
        String originalLanguage,
        UUID authorId,
        String featuredImageUrl,
        NewsStatus status,
        OffsetDateTime publishedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
