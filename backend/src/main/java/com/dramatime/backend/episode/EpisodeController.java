package com.dramatime.backend.episode;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

import com.dramatime.backend.episode.dto.EpisodeResponse;
import com.dramatime.backend.episode.dto.CreateEpisodeRequest;
import com.dramatime.backend.episode.dto.UpdateEpisodeRequest;

@RestController
@RequestMapping("/api/v1")
public class EpisodeController {

    private final EpisodeService episodeService;

    public EpisodeController(EpisodeService episodeService) {
        this.episodeService = episodeService;
    }

    @GetMapping("/seasons/{seasonId}/episodes")
    public ResponseEntity<List<EpisodeResponse>> getEpisodesBySeason(
            @PathVariable UUID seasonId
    ) {
        return ResponseEntity.ok(
                episodeService.getEpisodesBySeason(seasonId)
        );
    }

    @GetMapping("/episodes/{id}")
    public ResponseEntity<EpisodeResponse> getEpisodeById(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(
                episodeService.getEpisodeById(id)
        );
    }

    @PostMapping("/seasons/{seasonId}/episodes")
    public ResponseEntity<EpisodeResponse> createEpisode(
            @PathVariable UUID seasonId,
            @Valid @RequestBody CreateEpisodeRequest request
    ) {
        EpisodeResponse response = episodeService.createEpisode(seasonId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/episodes/{id}")
    public ResponseEntity<EpisodeResponse> updateEpisode(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEpisodeRequest request
    ) {
        return ResponseEntity.ok(
                episodeService.updateEpisode(id, request)
        );
    }

    @DeleteMapping("/episodes/{id}")
    public ResponseEntity<Void> deleteEpisode(
            @PathVariable UUID id
    ) {
        episodeService.deleteEpisode(id);
        return ResponseEntity.noContent().build();
    }
}
