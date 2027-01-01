
package com.dramatime.backend.media;

import com.dramatime.backend.media.dto.MediaAssetResponse;
import org.springframework.stereotype.Component;

@Component
public class MediaAssetMapper {

    public MediaAssetResponse toResponse(MediaAsset mediaAsset) {
        return new MediaAssetResponse(
                mediaAsset.getId(),
                mediaAsset.getUploadedBy() != null
                        ? mediaAsset.getUploadedBy().getId()
                        : null,
                mediaAsset.getFileName(),
                mediaAsset.getFileUrl(),
                mediaAsset.getStorageKey(),
                mediaAsset.getMediaType(),
                mediaAsset.getMimeType(),
                mediaAsset.getFileSize(),
                mediaAsset.getCreatedAt()
        );
    }
}
