package com.dramatime.backend.favorite;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FavoriteRepository extends JpaRepository<Favorite, UUID> {

    List<Favorite> findByUser_IdOrderByCreatedAtDesc(UUID userId);

    Optional<Favorite> findByUser_IdAndProduction_Id(
            UUID userId,
            UUID productionId
    );

    boolean existsByUser_IdAndProduction_Id(
            UUID userId,
            UUID productionId
    );

    void deleteByUser_IdAndProduction_Id(
            UUID userId,
            UUID productionId
    );
}