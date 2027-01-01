
package com.dramatime.backend.media;

import com.dramatime.backend.media.dto.CreateMediaAssetRequest;
import com.dramatime.backend.media.dto.MediaAssetResponse;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/media-assets")
public class MediaAssetController {

    private final MediaAssetService mediaAssetService;
    private final UserRepository userRepository;

    public MediaAssetController(
            MediaAssetService mediaAssetService,
            UserRepository userRepository
    ) {
        this.mediaAssetService = mediaAssetService;
        this.userRepository = userRepository;
    }

    private UUID getCurrentUserId(Principal principal) {
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return user.getId();
    }

    @GetMapping
    public ResponseEntity<List<MediaAssetResponse>> getMyMediaAssets(
            Principal principal
    ) {
        return ResponseEntity.ok(
                mediaAssetService.getUserMediaAssets(getCurrentUserId(principal))
        );
    }

    @GetMapping("/type/{mediaType}")
    public ResponseEntity<List<MediaAssetResponse>> getMyMediaAssetsByType(
            @PathVariable MediaType mediaType,
            Principal principal
    ) {
        return ResponseEntity.ok(
                mediaAssetService.getUserMediaAssetsByType(
                        getCurrentUserId(principal),
                        mediaType
                )
        );
    }

    @PostMapping
    public ResponseEntity<MediaAssetResponse> createMediaAsset(
            @Valid @RequestBody CreateMediaAssetRequest request,
            Principal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                mediaAssetService.createMediaAsset(
                        getCurrentUserId(principal),
                        request
                )
        );
    }

    @GetMapping("/{mediaAssetId}")
    public ResponseEntity<MediaAssetResponse> getMediaAsset(
            @PathVariable UUID mediaAssetId,
            Principal principal
    ) {
        return ResponseEntity.ok(
                mediaAssetService.getMediaAsset(
                        mediaAssetId,
                        getCurrentUserId(principal)
                )
        );
    }

    @DeleteMapping("/{mediaAssetId}")
    public ResponseEntity<Void> deleteMediaAsset(
            @PathVariable UUID mediaAssetId,
            Principal principal
    ) {
        mediaAssetService.deleteMediaAsset(
                mediaAssetId,
                getCurrentUserId(principal)
        );

        return ResponseEntity.noContent().build();
    }
}
