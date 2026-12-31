package com.dramatime.backend.watchlist.dto;

import com.dramatime.backend.watchlist.WatchStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserProductionStatusResponse(
        UUID id,
        UUID productionId,
        String productionTitle,
        WatchStatus status,
        OffsetDateTime startedAt,
        OffsetDateTime completedAt,
        OffsetDateTime updatedAt
) {}