package com.dramatime.backend.network;

import com.dramatime.backend.network.dto.ProductionNetworkResponse;
import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionNotFoundException;
import com.dramatime.backend.production.ProductionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProductionNetworkService {

    private final ProductionRepository productionRepository;
    private final NetworkRepository networkRepository;
    private final ProductionNetworkRepository productionNetworkRepository;

    public ProductionNetworkService(
            ProductionRepository productionRepository,
            NetworkRepository networkRepository,
            ProductionNetworkRepository productionNetworkRepository
    ) {
        this.productionRepository = productionRepository;
        this.networkRepository = networkRepository;
        this.productionNetworkRepository = productionNetworkRepository;
    }

    public ProductionNetworkResponse assignNetworkToProduction(
            UUID productionId,
            UUID networkId,
            NetworkRelationshipType relationshipType
    ) {
        Production production = productionRepository.findById(productionId)
                .orElseThrow(() -> new ProductionNotFoundException(
                        "Production not found"
                ));

        Network network = networkRepository.findByIdAndActiveTrue(networkId)
                .orElseThrow(() -> new NetworkNotFoundException(
                        "Network not found"
                ));

        if (productionNetworkRepository.existsByProductionIdAndNetworkId(
                productionId, networkId)) {
            throw new IllegalArgumentException(
                    "This network is already assigned to this production"
            );
        }

        ProductionNetwork association = new ProductionNetwork(
                production,
                network,
                relationshipType
        );

        ProductionNetwork saved = productionNetworkRepository.saveAndFlush(
                association
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductionNetworkResponse> getNetworksByProduction(
            UUID productionId
    ) {
        if (!productionRepository.existsById(productionId)) {
            throw new ProductionNotFoundException("Production not found");
        }

        return productionNetworkRepository.findByProductionId(productionId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductionNetworkResponse> getProductionsByNetwork(
            UUID networkId
    ) {
        if (!networkRepository.findByIdAndActiveTrue(networkId).isPresent()) {
            throw new NetworkNotFoundException("Network not found");
        }

        return productionNetworkRepository.findByNetworkId(networkId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public void removeNetworkFromProduction(
            UUID productionId,
            UUID networkId
    ) {
        ProductionNetworkId id = new ProductionNetworkId(
                productionId,
                networkId
        );

        ProductionNetwork association = productionNetworkRepository
                .findById(id)
                .orElseThrow(() -> new NetworkNotFoundException(
                        "Network association not found"
                ));

        productionNetworkRepository.delete(association);
    }

    private ProductionNetworkResponse toResponse(
            ProductionNetwork association
    ) {
        return new ProductionNetworkResponse(
                association.getProductionId(),
                association.getNetworkId(),
                association.getRelationshipType(),
                association.getCreatedAt()
        );
    }
}