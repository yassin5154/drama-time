package com.dramatime.backend.network.dto;

import com.dramatime.backend.network.NetworkRelationshipType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ProductionNetworkResponse(
        UUID productionId,
        UUID networkId,
        NetworkRelationshipType relationshipType,
        OffsetDateTime createdAt
) {
}