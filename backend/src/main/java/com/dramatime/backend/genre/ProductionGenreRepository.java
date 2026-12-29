package com.dramatime.backend.genre;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductionGenreRepository
        extends JpaRepository<ProductionGenre, ProductionGenreId> {

    List<ProductionGenre> findByGenreId(UUID genreId);

    List<ProductionGenre> findByProductionId(UUID productionId);

    boolean existsByProductionIdAndGenreId(
            UUID productionId,
            UUID genreId
    );
}