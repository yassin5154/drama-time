package com.dramatime.backend.network.dto;

import com.dramatime.backend.network.NetworkType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record NetworkResponse(
        UUID id,
        String name,
        String slug,
        String countryCode,
        NetworkType networkType,
        String logoUrl,
        String websiteUrl,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}