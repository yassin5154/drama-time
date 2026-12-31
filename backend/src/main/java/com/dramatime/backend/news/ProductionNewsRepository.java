
package com.dramatime.backend.news;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductionNewsRepository
        extends JpaRepository<ProductionNews, ProductionNewsId> {

    List<ProductionNews> findByProductionId(UUID productionId);

    List<ProductionNews> findByNewsId(UUID newsId);

    Optional<ProductionNews> findByProductionIdAndNewsId(
            UUID productionId,
            UUID newsId
    );

    boolean existsByProductionIdAndNewsId(
            UUID productionId,
            UUID newsId
    );
}
