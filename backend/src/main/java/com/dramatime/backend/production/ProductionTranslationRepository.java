
package com.dramatime.backend.production;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductionTranslationRepository
        extends JpaRepository<ProductionTranslation, UUID> {

    List<ProductionTranslation> findByProduction_IdOrderByLanguageCodeAsc(
            UUID productionId
    );

    Optional<ProductionTranslation> findByProduction_IdAndLanguageCode(
            UUID productionId,
            String languageCode
    );

    boolean existsByProduction_IdAndLanguageCode(
            UUID productionId,
            String languageCode
    );
}
