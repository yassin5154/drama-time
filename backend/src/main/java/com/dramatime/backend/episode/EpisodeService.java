package com.dramatime.backend.episode;

import com.dramatime.backend.season.SeasonNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dramatime.backend.season.Season;
import com.dramatime.backend.season.SeasonRepository;
import com.dramatime.backend.episode.dto.CreateEpisodeRequest;
import com.dramatime.backend.episode.dto.UpdateEpisodeRequest;
import com.dramatime.backend.episode.dto.EpisodeResponse;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class EpisodeService {

    private final EpisodeRepository episodeRepository;
    private final SeasonRepository seasonRepository;

    public EpisodeService(
            EpisodeRepository episodeRepository,
            SeasonRepository seasonRepository
    ) {
        this.episodeRepository = episodeRepository;
        this.seasonRepository = seasonRepository;
    }

    private EpisodeResponse toResponse(Episode episode) {
        return new EpisodeResponse(
                episode.getId(),
                episode.getSeason().getId(),
                episode.getEpisodeNumber(),
                episode.getTitle(),
                episode.getDescription(),
                episode.getAirDate(),
                episode.getRuntimeMinutes(),
                episode.getThumbnailUrl(),
                episode.getCreatedAt(),
                episode.getUpdatedAt()
        );
    }

    private Episode findEpisode(UUID id) {
        return episodeRepository.findById(id)
                .orElseThrow(() -> new EpisodeNotFoundException(id));
    }

    public List<EpisodeResponse> getEpisodesBySeason(UUID seasonId) {
        if (!seasonRepository.existsById(seasonId)) {
            throw new com.dramatime.backend.season.SeasonNotFoundException(seasonId);
        }

        return episodeRepository.findBySeasonIdOrderByEpisodeNumberAsc(seasonId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public EpisodeResponse getEpisodeById(UUID id) {
        Episode episode = findEpisode(id);
        return toResponse(episode);
    }

    public EpisodeResponse createEpisode(
            UUID seasonId,
            CreateEpisodeRequest request
    ) {
        Season season = seasonRepository.findById(seasonId)
                .orElseThrow(() -> new SeasonNotFoundException(seasonId));

        if (episodeRepository.existsBySeasonIdAndEpisodeNumber(
                seasonId,
                request.episodeNumber()
        )) {
            throw new IllegalArgumentException(
                    "Episode number " + request.episodeNumber()
                            + " already exists in this season"
            );
        }

        Episode episode = new Episode();
        episode.setSeason(season);
        episode.setEpisodeNumber(request.episodeNumber());
        episode.setTitle(request.title());
        episode.setDescription(request.description());
        episode.setAirDate(request.airDate());
        episode.setRuntimeMinutes(request.runtimeMinutes());
        episode.setThumbnailUrl(request.thumbnailUrl());

        Episode savedEpisode = episodeRepository.saveAndFlush(episode);

        return toResponse(savedEpisode);
    }

    public EpisodeResponse updateEpisode(
            UUID id,
            UpdateEpisodeRequest request
    ) {
        Episode episode = findEpisode(id);

        Integer newEpisodeNumber = request.episodeNumber() != null
                ? request.episodeNumber()
                : episode.getEpisodeNumber();

        if (!newEpisodeNumber.equals(episode.getEpisodeNumber())
                && episodeRepository.existsBySeasonIdAndEpisodeNumber(
                episode.getSeason().getId(),
                newEpisodeNumber
        )) {
            throw new IllegalArgumentException(
                    "Episode number " + newEpisodeNumber
                            + " already exists in this season"
            );
        }

        if (request.episodeNumber() != null) {
            episode.setEpisodeNumber(request.episodeNumber());
        }

        if (request.title() != null) {
            episode.setTitle(request.title());
        }

        if (request.description() != null) {
            episode.setDescription(request.description());
        }

        if (request.airDate() != null) {
            episode.setAirDate(request.airDate());
        }

        if (request.runtimeMinutes() != null) {
            episode.setRuntimeMinutes(request.runtimeMinutes());
        }

        if (request.thumbnailUrl() != null) {
            episode.setThumbnailUrl(request.thumbnailUrl());
        }

        Episode updatedEpisode = episodeRepository.saveAndFlush(episode);

        return toResponse(updatedEpisode);
    }

    public void deleteEpisode(UUID id) {
        Episode episode = findEpisode(id);
        episodeRepository.delete(episode);
    }


}
