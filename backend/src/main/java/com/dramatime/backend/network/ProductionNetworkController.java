package com.dramatime.backend.network;

import com.dramatime.backend.network.dto.NetworkRelationshipRequest;
import com.dramatime.backend.network.dto.ProductionNetworkResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class ProductionNetworkController {

    private final ProductionNetworkService productionNetworkService;

    public ProductionNetworkController(
            ProductionNetworkService productionNetworkService
    ) {
        this.productionNetworkService = productionNetworkService;
    }

    @PostMapping("/api/v1/productions/{productionId}/networks/{networkId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductionNetworkResponse assignNetwork(
            @PathVariable UUID productionId,
            @PathVariable UUID networkId,
            @Valid @RequestBody NetworkRelationshipRequest request
    ) {
        return productionNetworkService.assignNetworkToProduction(
                productionId,
                networkId,
                request.relationshipType()
        );
    }

    @GetMapping("/api/v1/productions/{productionId}/networks")
    public List<ProductionNetworkResponse> getNetworksByProduction(
            @PathVariable UUID productionId
    ) {
        return productionNetworkService.getNetworksByProduction(productionId);
    }

    @GetMapping("/api/v1/networks/{networkId}/productions")
    public List<ProductionNetworkResponse> getProductionsByNetwork(
            @PathVariable UUID networkId
    ) {
        return productionNetworkService.getProductionsByNetwork(networkId);
    }

    @DeleteMapping("/api/v1/productions/{productionId}/networks/{networkId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeNetwork(
            @PathVariable UUID productionId,
            @PathVariable UUID networkId
    ) {
        productionNetworkService.removeNetworkFromProduction(
                productionId,
                networkId
        );
    }
}