
package com.dramatime.backend.media;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MediaAssetRepository extends JpaRepository<MediaAsset, UUID> {

    List<MediaAsset> findAllByOrderByCreatedAtDesc();

    List<MediaAsset> findByMediaTypeOrderByCreatedAtDesc(MediaType mediaType);

    List<MediaAsset> findByUploadedBy_IdOrderByCreatedAtDesc(UUID userId);

    Optional<MediaAsset> findByStorageKey(String storageKey);

    Optional<MediaAsset> findByIdAndUploadedBy_Id(UUID id, UUID userId);
}
