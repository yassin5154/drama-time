package com.dramatime.backend.watchlist;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WatchlistRepository extends JpaRepository<Watchlist, UUID> {

    List<Watchlist> findByUser_IdOrderByCreatedAtDesc(UUID userId);

    Optional<Watchlist> findByUser_IdAndProduction_Id(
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