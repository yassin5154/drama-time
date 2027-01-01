
package com.dramatime.backend.media;

import com.dramatime.backend.media.dto.CreateMediaAssetRequest;
import com.dramatime.backend.media.dto.MediaAssetResponse;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MediaAssetServiceTest {

    private MediaAssetRepository mediaAssetRepository;
    private MediaAssetMapper mediaAssetMapper;
    private UserRepository userRepository;
    private MediaAssetService mediaAssetService;

    @BeforeEach
    void setUp() {
        mediaAssetRepository = mock(MediaAssetRepository.class);
        mediaAssetMapper = new MediaAssetMapper();
        userRepository = mock(UserRepository.class);

        mediaAssetService = new MediaAssetService(
                mediaAssetRepository,
                mediaAssetMapper,
                userRepository
        );
    }

    private CreateMediaAssetRequest createRequest() {
        return new CreateMediaAssetRequest(
                "poster.jpg",
                "https://example.com/poster.jpg",
                "media/poster.jpg",
                MediaType.IMAGE,
                "image/jpeg",
                102400L
        );
    }

    private MediaAsset createMediaAsset(User user) {
        MediaAsset mediaAsset = new MediaAsset();
        mediaAsset.setUploadedBy(user);
        mediaAsset.setFileName("poster.jpg");
        mediaAsset.setFileUrl("https://example.com/poster.jpg");
        mediaAsset.setStorageKey("media/poster.jpg");
        mediaAsset.setMediaType(MediaType.IMAGE);
        mediaAsset.setMimeType("image/jpeg");
        mediaAsset.setFileSize(102400L);
        return mediaAsset;
    }


    @Test
    void getUserMediaAssetsShouldReturnUserMediaAssets() {
        UUID userId = UUID.randomUUID();

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        MediaAsset mediaAsset = createMediaAsset(user);

        when(mediaAssetRepository
                .findByUploadedBy_IdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(mediaAsset));

        List<MediaAssetResponse> result =
                mediaAssetService.getUserMediaAssets(userId);

        assertEquals(1, result.size());
        assertEquals("poster.jpg", result.get(0).fileName());
        assertEquals(userId, result.get(0).uploadedBy());

        verify(mediaAssetRepository)
                .findByUploadedBy_IdOrderByCreatedAtDesc(userId);
    }


    @Test
    void getUserMediaAssetsByTypeShouldReturnOnlyRequestedType() {
        UUID userId = UUID.randomUUID();

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        MediaAsset image = createMediaAsset(user);

        MediaAsset video = new MediaAsset();
        video.setUploadedBy(user);
        video.setFileName("trailer.mp4");
        video.setFileUrl("https://example.com/trailer.mp4");
        video.setStorageKey("media/trailer.mp4");
        video.setMediaType(MediaType.VIDEO);
        video.setMimeType("video/mp4");
        video.setFileSize(204800L);

        when(mediaAssetRepository
                .findByUploadedBy_IdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(image, video));

        List<MediaAssetResponse> result =
                mediaAssetService.getUserMediaAssetsByType(
                        userId,
                        MediaType.IMAGE
                );

        assertEquals(1, result.size());
        assertEquals(MediaType.IMAGE, result.get(0).mediaType());
        assertEquals("poster.jpg", result.get(0).fileName());
    }


    @Test
    void createMediaAssetShouldCreateMediaAssetSuccessfully() {
        UUID userId = UUID.randomUUID();

        User user = mock(User.class);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        when(mediaAssetRepository.findByStorageKey("media/poster.jpg"))
                .thenReturn(Optional.empty());

        when(mediaAssetRepository.save(any(MediaAsset.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MediaAssetResponse result =
                mediaAssetService.createMediaAsset(userId, createRequest());

        assertEquals("poster.jpg", result.fileName());
        assertEquals(MediaType.IMAGE, result.mediaType());
        assertEquals("media/poster.jpg", result.storageKey());
        assertEquals(102400L, result.fileSize());

        verify(mediaAssetRepository).save(any(MediaAsset.class));
    }


    @Test
    void createMediaAssetShouldThrowExceptionWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mediaAssetService.createMediaAsset(userId, createRequest())
        );

        assertEquals("User not found", exception.getMessage());

        verify(mediaAssetRepository, never()).save(any(MediaAsset.class));
    }


    @Test
    void createMediaAssetShouldThrowExceptionWhenStorageKeyAlreadyExists() {
        UUID userId = UUID.randomUUID();

        User user = mock(User.class);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        MediaAsset existingAsset = createMediaAsset(user);

        when(mediaAssetRepository.findByStorageKey("media/poster.jpg"))
                .thenReturn(Optional.of(existingAsset));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> mediaAssetService.createMediaAsset(userId, createRequest())
        );

        assertEquals("Storage key already exists", exception.getMessage());

        verify(mediaAssetRepository, never()).save(any(MediaAsset.class));
    }


    @Test
    void getMediaAssetShouldReturnMediaAssetWhenItBelongsToUser() {
        UUID userId = UUID.randomUUID();
        UUID mediaAssetId = UUID.randomUUID();

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        MediaAsset mediaAsset = mock(MediaAsset.class);

        when(mediaAsset.getId()).thenReturn(mediaAssetId);
        when(mediaAsset.getUploadedBy()).thenReturn(user);
        when(mediaAsset.getFileName()).thenReturn("poster.jpg");
        when(mediaAsset.getMediaType()).thenReturn(MediaType.IMAGE);

        when(mediaAssetRepository.findByIdAndUploadedBy_Id(mediaAssetId, userId))
                .thenReturn(Optional.of(mediaAsset));

        MediaAssetResponse result =
                mediaAssetService.getMediaAsset(mediaAssetId, userId);

        assertEquals(mediaAssetId, result.id());
        assertEquals("poster.jpg", result.fileName());
        assertEquals(MediaType.IMAGE, result.mediaType());
        assertEquals(userId, result.uploadedBy());
    }


    @Test
    void getMediaAssetShouldThrowExceptionWhenMediaAssetDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID mediaAssetId = UUID.randomUUID();

        when(mediaAssetRepository.findByIdAndUploadedBy_Id(mediaAssetId, userId))
                .thenReturn(Optional.empty());

        MediaAssetNotFoundException exception = assertThrows(
                MediaAssetNotFoundException.class,
                () -> mediaAssetService.getMediaAsset(mediaAssetId, userId)
        );

        assertEquals("Media asset not found", exception.getMessage());
    }


    @Test
    void deleteMediaAssetShouldDeleteExistingMediaAsset() {
        UUID userId = UUID.randomUUID();
        UUID mediaAssetId = UUID.randomUUID();

        MediaAsset mediaAsset = mock(MediaAsset.class);

        when(mediaAssetRepository.findByIdAndUploadedBy_Id(mediaAssetId, userId))
                .thenReturn(Optional.of(mediaAsset));

        assertDoesNotThrow(
                () -> mediaAssetService.deleteMediaAsset(mediaAssetId, userId)
        );

        verify(mediaAssetRepository).delete(mediaAsset);
    }


    @Test
    void deleteMediaAssetShouldThrowExceptionWhenMediaAssetDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID mediaAssetId = UUID.randomUUID();

        when(mediaAssetRepository.findByIdAndUploadedBy_Id(mediaAssetId, userId))
                .thenReturn(Optional.empty());

        MediaAssetNotFoundException exception = assertThrows(
                MediaAssetNotFoundException.class,
                () -> mediaAssetService.getMediaAsset(mediaAssetId, userId)
        );

        assertEquals("Media asset not found", exception.getMessage());

        verify(mediaAssetRepository, never()).delete(any(MediaAsset.class));
    }

}
