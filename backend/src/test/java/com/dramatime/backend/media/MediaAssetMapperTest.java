
package com.dramatime.backend.media;

import com.dramatime.backend.media.dto.MediaAssetResponse;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MediaAssetMapperTest {

    private final MediaAssetMapper mediaAssetMapper = new MediaAssetMapper();

    @Test
    void toResponseShouldMapMediaAssetSuccessfully() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.now();

        MediaAsset mediaAsset = mock(MediaAsset.class);

        when(mediaAsset.getId()).thenReturn(id);
        when(mediaAsset.getUploadedBy()).thenReturn(mock(
                com.dramatime.backend.user.User.class
        ));
        when(mediaAsset.getUploadedBy().getId()).thenReturn(userId);
        when(mediaAsset.getFileName()).thenReturn("poster.jpg");
        when(mediaAsset.getFileUrl()).thenReturn("https://example.com/poster.jpg");
        when(mediaAsset.getStorageKey()).thenReturn("media/poster.jpg");
        when(mediaAsset.getMediaType()).thenReturn(MediaType.IMAGE);
        when(mediaAsset.getMimeType()).thenReturn("image/jpeg");
        when(mediaAsset.getFileSize()).thenReturn(102400L);
        when(mediaAsset.getCreatedAt()).thenReturn(createdAt);

        MediaAssetResponse response = mediaAssetMapper.toResponse(mediaAsset);

        assertEquals(id, response.id());
        assertEquals(userId, response.uploadedBy());
        assertEquals("poster.jpg", response.fileName());
        assertEquals("https://example.com/poster.jpg", response.fileUrl());
        assertEquals("media/poster.jpg", response.storageKey());
        assertEquals(MediaType.IMAGE, response.mediaType());
        assertEquals("image/jpeg", response.mimeType());
        assertEquals(102400L, response.fileSize());
        assertEquals(createdAt, response.createdAt());
    }

    @Test
    void toResponseShouldHandleNullUploadedBy() {
        MediaAsset mediaAsset = mock(MediaAsset.class);

        when(mediaAsset.getUploadedBy()).thenReturn(null);

        MediaAssetResponse response = mediaAssetMapper.toResponse(mediaAsset);

        assertNull(response.uploadedBy());
    }
}
