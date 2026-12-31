package com.dramatime.backend.watchlist;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserProductionStatusRepository
        extends JpaRepository<UserProductionStatus, UUID> {

    List<UserProductionStatus> findByUser_IdOrderByUpdatedAtDesc(UUID userId);

    Optional<UserProductionStatus> findByUser_IdAndProduction_Id(
            UUID userId,
            UUID productionId
    );

    boolean existsByUser_IdAndProduction_Id(
            UUID userId,
            UUID productionId
    );
}