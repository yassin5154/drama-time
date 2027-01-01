
package com.dramatime.backend.media;

import com.dramatime.backend.media.dto.CreateMediaAssetRequest;
import com.dramatime.backend.media.dto.MediaAssetResponse;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MediaAssetService {

    private final MediaAssetRepository mediaAssetRepository;
    private final MediaAssetMapper mediaAssetMapper;
    private final UserRepository userRepository;

    public MediaAssetService(
            MediaAssetRepository mediaAssetRepository,
            MediaAssetMapper mediaAssetMapper,
            UserRepository userRepository
    ) {
        this.mediaAssetRepository = mediaAssetRepository;
        this.mediaAssetMapper = mediaAssetMapper;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<MediaAssetResponse> getUserMediaAssets(UUID userId) {
        return mediaAssetRepository
                .findByUploadedBy_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(mediaAssetMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MediaAssetResponse> getUserMediaAssetsByType(
            UUID userId,
            MediaType mediaType
    ) {
        return mediaAssetRepository
                .findByUploadedBy_IdOrderByCreatedAtDesc(userId)
                .stream()
                .filter(asset -> asset.getMediaType() == mediaType)
                .map(mediaAssetMapper::toResponse)
                .toList();
    }

    public MediaAssetResponse createMediaAsset(
            UUID userId,
            CreateMediaAssetRequest request
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (mediaAssetRepository.findByStorageKey(request.storageKey()).isPresent()) {
            throw new IllegalArgumentException("Storage key already exists");
        }

        MediaAsset mediaAsset = new MediaAsset();
        mediaAsset.setUploadedBy(user);
        mediaAsset.setFileName(request.fileName());
        mediaAsset.setFileUrl(request.fileUrl());
        mediaAsset.setStorageKey(request.storageKey());
        mediaAsset.setMediaType(request.mediaType());
        mediaAsset.setMimeType(request.mimeType());
        mediaAsset.setFileSize(request.fileSize());

        return mediaAssetMapper.toResponse(
                mediaAssetRepository.save(mediaAsset)
        );
    }

    @Transactional(readOnly = true)
    public MediaAssetResponse getMediaAsset(UUID mediaAssetId, UUID userId) {
        MediaAsset mediaAsset = mediaAssetRepository
                .findByIdAndUploadedBy_Id(mediaAssetId, userId)
                .orElseThrow(() -> new MediaAssetNotFoundException("Media asset not found"));

        return mediaAssetMapper.toResponse(mediaAsset);
    }

    public void deleteMediaAsset(UUID mediaAssetId, UUID userId) {
        MediaAsset mediaAsset = mediaAssetRepository
                .findByIdAndUploadedBy_Id(mediaAssetId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Media asset not found"));

        mediaAssetRepository.delete(mediaAsset);
    }
}
