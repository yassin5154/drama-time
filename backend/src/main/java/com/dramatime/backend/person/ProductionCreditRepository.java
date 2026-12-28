package com.dramatime.backend.person;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductionCreditRepository
        extends JpaRepository<ProductionCredit, UUID> {

    List<ProductionCredit> findByPersonId(UUID personId);

    List<ProductionCredit> findByProductionId(UUID productionId);

    List<ProductionCredit> findByProductionIdOrderByDisplayOrderAsc(
            UUID productionId
    );

    Optional<ProductionCredit> findByIdAndPersonId(UUID id, UUID personId);

    List<ProductionCredit> findByProductionIdOrderByDisplayOrderAscIdAsc(
            UUID productionId
    );
}