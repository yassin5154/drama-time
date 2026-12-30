package com.dramatime.backend.season;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionNotFoundException;
import com.dramatime.backend.production.ProductionRepository;
import com.dramatime.backend.season.dto.CreateSeasonRequest;
import com.dramatime.backend.season.dto.SeasonResponse;
import com.dramatime.backend.season.dto.UpdateSeasonRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SeasonService {

    private final SeasonRepository seasonRepository;
    private final ProductionRepository productionRepository;

    public SeasonService(
            SeasonRepository seasonRepository,
            ProductionRepository productionRepository
    ) {
        this.seasonRepository = seasonRepository;
        this.productionRepository = productionRepository;
    }

    @Transactional(readOnly = true)
    public List<SeasonResponse> getSeasonsByProduction(UUID productionId) {
        if (!productionRepository.existsById(productionId)) {
            throw new ProductionNotFoundException(
                    "Production not found with id: " + productionId
            );
        }

        return seasonRepository
                .findByProductionIdOrderBySeasonNumberAsc(productionId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SeasonResponse getSeasonById(UUID id) {
        return toResponse(findSeason(id));
    }

    public SeasonResponse createSeason(
            UUID productionId,
            CreateSeasonRequest request
    ) {
        Production production = productionRepository.findById(productionId)
                .orElseThrow(() -> new ProductionNotFoundException(
                        "Production not found with id: " + productionId
                ));

        validateDates(request.releaseDate(), request.endDate());

        if (seasonRepository.existsByProductionIdAndSeasonNumber(
                productionId,
                request.seasonNumber()
        )) {
            throw new IllegalArgumentException(
                    "This production already has a season with this number"
            );
        }

        Season season = new Season();
        season.setProduction(production);
        season.setSeasonNumber(request.seasonNumber());
        season.setName(request.name());
        season.setDescription(request.description());
        season.setReleaseDate(request.releaseDate());
        season.setEndDate(request.endDate());
        season.setPosterUrl(request.posterUrl());

        Season savedSeason = seasonRepository.saveAndFlush(season);

        return toResponse(savedSeason);
    }

    public SeasonResponse updateSeason(
            UUID id,
            UpdateSeasonRequest request
    ) {
        Season season = findSeason(id);

        Integer seasonNumber = request.seasonNumber() != null
                ? request.seasonNumber()
                : season.getSeasonNumber();

        LocalDate releaseDate = request.releaseDate() != null
                ? request.releaseDate()
                : season.getReleaseDate();

        LocalDate endDate = request.endDate() != null
                ? request.endDate()
                : season.getEndDate();

        validateDates(releaseDate, endDate);

        if (seasonRepository.findByProductionIdAndSeasonNumber(
                season.getProduction().getId(),
                seasonNumber
        ).filter(existing -> !existing.getId().equals(id)).isPresent()) {
            throw new IllegalArgumentException(
                    "This production already has a season with this number"
            );
        }

        if (request.seasonNumber() != null) {
            season.setSeasonNumber(seasonNumber);
        }
        if (request.name() != null) {
            season.setName(request.name());
        }
        if (request.description() != null) {
            season.setDescription(request.description());
        }
        if (request.releaseDate() != null) {
            season.setReleaseDate(releaseDate);
        }
        if (request.endDate() != null) {
            season.setEndDate(endDate);
        }
        if (request.posterUrl() != null) {
            season.setPosterUrl(request.posterUrl());
        }

        Season updatedSeason = seasonRepository.saveAndFlush(season);

        return toResponse(updatedSeason);
    }

    public void deleteSeason(UUID id) {
        Season season = findSeason(id);
        seasonRepository.delete(season);
    }

    private Season findSeason(UUID id) {
        return seasonRepository.findById(id)
                .orElseThrow(() -> new SeasonNotFoundException(id));
    }

    private void validateDates(LocalDate releaseDate, LocalDate endDate) {
        if (releaseDate != null
                && endDate != null
                && endDate.isBefore(releaseDate)) {
            throw new IllegalArgumentException(
                    "Season end date cannot be before its release date"
            );
        }
    }

    private SeasonResponse toResponse(Season season) {
        return new SeasonResponse(
                season.getId(),
                season.getProduction().getId(),
                season.getSeasonNumber(),
                season.getName(),
                season.getDescription(),
                season.getReleaseDate(),
                season.getEndDate(),
                season.getPosterUrl(),
                season.getCreatedAt(),
                season.getUpdatedAt()
        );
    }
}