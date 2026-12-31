package com.dramatime.backend.watchlist.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record WatchlistResponse(
        UUID id,
        UUID productionId,
        String productionTitle,
        OffsetDateTime addedAt
) {
}