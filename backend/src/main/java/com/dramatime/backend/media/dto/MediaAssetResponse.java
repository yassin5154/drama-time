
package com.dramatime.backend.media.dto;

import com.dramatime.backend.media.MediaType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MediaAssetResponse(
        UUID id,
        UUID uploadedBy,
        String fileName,
        String fileUrl,
        String storageKey,
        MediaType mediaType,
        String mimeType,
        long fileSize,
        OffsetDateTime createdAt
) {
}
