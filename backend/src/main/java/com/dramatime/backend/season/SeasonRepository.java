package com.dramatime.backend.season;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SeasonRepository extends JpaRepository<Season, UUID> {

    List<Season> findByProductionIdOrderBySeasonNumberAsc(UUID productionId);

    Optional<Season> findByProductionIdAndSeasonNumber(
            UUID productionId,
            Integer seasonNumber
    );

    boolean existsByProductionIdAndSeasonNumber(
            UUID productionId,
            Integer seasonNumber
    );
}