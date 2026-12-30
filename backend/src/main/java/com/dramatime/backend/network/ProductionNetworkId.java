package com.dramatime.backend.network;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ProductionNetworkId implements Serializable {

    private UUID productionId;
    private UUID networkId;

    public ProductionNetworkId() {
    }

    public ProductionNetworkId(UUID productionId, UUID networkId) {
        this.productionId = productionId;
        this.networkId = networkId;
    }

    public UUID getProductionId() {
        return productionId;
    }

    public UUID getNetworkId() {
        return networkId;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof ProductionNetworkId that)) {
            return false;
        }

        return Objects.equals(productionId, that.productionId)
                && Objects.equals(networkId, that.networkId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productionId, networkId);
    }
}