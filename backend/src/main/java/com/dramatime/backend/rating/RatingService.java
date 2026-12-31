package com.dramatime.backend.rating;

import com.dramatime.backend.production.ProductionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionNotFoundException;
import com.dramatime.backend.rating.dto.CreateRatingRequest;
import com.dramatime.backend.rating.dto.RatingResponse;

import java.time.LocalDate;
import java.util.UUID;

import java.util.List;

import com.dramatime.backend.rating.dto.UpdateRatingRequest;

@Service
@Transactional
public class RatingService {

    private final RatingRepository ratingRepository;
    private final ProductionRepository productionRepository;

    public RatingService(
            RatingRepository ratingRepository,
            ProductionRepository productionRepository
    ) {
        this.ratingRepository = ratingRepository;
        this.productionRepository = productionRepository;
    }

    public RatingResponse createRating(
            UUID productionId,
            CreateRatingRequest request
    ) {
        Production production = productionRepository.findById(productionId)
                .orElseThrow(() -> new ProductionNotFoundException(
                        "Production not found with id: " + productionId
                ));

        boolean alreadyExists = ratingRepository
                .findByProductionIdAndBroadcastDateAndCategory(
                        productionId,
                        request.broadcastDate(),
                        request.category()
                )
                .isPresent();

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "A rating already exists for this production, date and category."
            );
        }

        Rating rating = new Rating(
                production,
                request.broadcastDate(),
                request.category(),
                request.ratingValue(),
                request.shareValue(),
                request.weeklyRank(),
                request.source()
        );

        Rating savedRating = ratingRepository.save(rating);

        return new RatingResponse(
                savedRating.getId(),
                productionId,
                savedRating.getBroadcastDate(),
                savedRating.getCategory(),
                savedRating.getRatingValue(),
                savedRating.getShareValue(),
                savedRating.getWeeklyRank(),
                savedRating.getSource(),
                savedRating.getCreatedAt()
        );
    }

    public RatingResponse getRatingById(UUID ratingId) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException(
                        "Rating not found with id: " + ratingId
                ));

        return mapToResponse(rating);
    }

    private RatingResponse mapToResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getProduction().getId(),
                rating.getBroadcastDate(),
                rating.getCategory(),
                rating.getRatingValue(),
                rating.getShareValue(),
                rating.getWeeklyRank(),
                rating.getSource(),
                rating.getCreatedAt()
        );
    }

    public List<RatingResponse> getRatingsByProduction(UUID productionId) {
        if (!productionRepository.existsById(productionId)) {
            throw new ProductionNotFoundException(
                    "Production not found with id: " + productionId
            );
        }

        return ratingRepository
                .findByProductionIdOrderByBroadcastDateDesc(productionId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<RatingResponse> getRatingsByCategory(
            UUID productionId,
            RatingCategory category
    ) {
        if (!productionRepository.existsById(productionId)) {
            throw new ProductionNotFoundException(
                    "Production not found with id: " + productionId
            );
        }

        return ratingRepository
                .findByProductionIdAndCategoryOrderByBroadcastDateDesc(
                        productionId,
                        category
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<RatingResponse> getRatingsByDate(
            UUID productionId,
            LocalDate broadcastDate
    ) {
        if (!productionRepository.existsById(productionId)) {
            throw new ProductionNotFoundException(
                    "Production not found with id: " + productionId
            );
        }

        return ratingRepository
                .findByProductionIdAndBroadcastDate(productionId, broadcastDate)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public RatingResponse getRatingByProductionDateAndCategory(
            UUID productionId,
            LocalDate broadcastDate,
            RatingCategory category
    ) {
        if (!productionRepository.existsById(productionId)) {
            throw new ProductionNotFoundException(
                    "Production not found with id: " + productionId
            );
        }

        Rating rating = ratingRepository
                .findByProductionIdAndBroadcastDateAndCategory(
                        productionId,
                        broadcastDate,
                        category
                )
                .orElseThrow(() -> new RatingNotFoundException(
                        "Rating not found for the specified production, date and category."
                ));

        return mapToResponse(rating);
    }

    public RatingResponse updateRating(
            UUID ratingId,
            UpdateRatingRequest request
    ) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException(
                        "Rating not found with id: " + ratingId
                ));

        if (request.ratingValue() != null) {
            rating.setRatingValue(request.ratingValue());
        }

        if (request.shareValue() != null) {
            rating.setShareValue(request.shareValue());
        }

        if (request.weeklyRank() != null) {
            rating.setWeeklyRank(request.weeklyRank());
        }

        if (request.source() != null) {
            rating.setSource(request.source());
        }

        Rating updatedRating = ratingRepository.save(rating);

        return mapToResponse(updatedRating);
    }

    public void deleteRating(UUID ratingId) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RatingNotFoundException(
                        "Rating not found with id: " + ratingId
                ));

        ratingRepository.delete(rating);
    }

    public List<RatingResponse> getRatingsByBroadcastDate(LocalDate broadcastDate) {
        return ratingRepository
                .findByBroadcastDateOrderByRatingValueDesc(broadcastDate)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

}