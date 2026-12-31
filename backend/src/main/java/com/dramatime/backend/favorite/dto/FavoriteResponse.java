package com.dramatime.backend.favorite.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record FavoriteResponse(
        UUID id,
        UUID productionId,
        String productionTitle,
        OffsetDateTime addedAt
) {}