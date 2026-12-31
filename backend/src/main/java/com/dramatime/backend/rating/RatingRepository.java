package com.dramatime.backend.rating;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RatingRepository extends JpaRepository<Rating, UUID> {

    List<Rating> findByProductionIdOrderByBroadcastDateDesc(UUID productionId);

    List<Rating> findByProductionIdAndCategoryOrderByBroadcastDateDesc(
            UUID productionId,
            RatingCategory category
    );

    List<Rating> findByProductionIdAndBroadcastDate(
            UUID productionId,
            LocalDate broadcastDate
    );

    Optional<Rating> findByProductionIdAndBroadcastDateAndCategory(
            UUID productionId,
            LocalDate broadcastDate,
            RatingCategory category
    );

    List<Rating> findByBroadcastDateOrderByRatingValueDesc(LocalDate broadcastDate);

}