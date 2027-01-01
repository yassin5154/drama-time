package com.dramatime.backend.review;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {

    List<Review> findByProduction_IdAndStatusOrderByCreatedAtDesc(
            UUID productionId,
            ReviewStatus status
    );

    List<Review> findByUser_IdOrderByUpdatedAtDesc(UUID userId);

    Optional<Review> findByUser_IdAndProduction_Id(
            UUID userId,
            UUID productionId
    );

    Optional<Review> findByIdAndUser_Id(UUID reviewId, UUID userId);

    boolean existsByUser_IdAndProduction_Id(
            UUID userId,
            UUID productionId
    );
}