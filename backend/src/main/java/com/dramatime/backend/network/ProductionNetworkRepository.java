package com.dramatime.backend.network;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductionNetworkRepository
        extends JpaRepository<ProductionNetwork, ProductionNetworkId> {

    List<ProductionNetwork> findByNetworkId(UUID networkId);

    List<ProductionNetwork> findByProductionId(UUID productionId);

    boolean existsByProductionIdAndNetworkId(
            UUID productionId,
            UUID networkId
    );
}