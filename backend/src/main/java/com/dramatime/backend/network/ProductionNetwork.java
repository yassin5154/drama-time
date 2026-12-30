package com.dramatime.backend.network;

import com.dramatime.backend.production.Production;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "production_networks")
@IdClass(ProductionNetworkId.class)
public class ProductionNetwork {

    @Id
    @Column(name = "production_id", nullable = false)
    private UUID productionId;

    @Id
    @Column(name = "network_id", nullable = false)
    private UUID networkId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("productionId")
    @JoinColumn(name = "production_id", nullable = false)
    private Production production;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("networkId")
    @JoinColumn(name = "network_id", nullable = false)
    private Network network;

    @Enumerated(EnumType.STRING)
    @Column(name = "relationship_type", nullable = false, length = 30)
    private NetworkRelationshipType relationshipType =
            NetworkRelationshipType.BROADCASTER;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected ProductionNetwork() {
    }

    public ProductionNetwork(
            Production production,
            Network network,
            NetworkRelationshipType relationshipType
    ) {
        this.production = production;
        this.network = network;
        this.productionId = production.getId();
        this.networkId = network.getId();
        this.relationshipType = relationshipType;
    }

    public UUID getProductionId() {
        return productionId;
    }

    public UUID getNetworkId() {
        return networkId;
    }

    public Production getProduction() {
        return production;
    }

    public Network getNetwork() {
        return network;
    }

    public NetworkRelationshipType getRelationshipType() {
        return relationshipType;
    }

    public void setRelationshipType(NetworkRelationshipType relationshipType) {
        this.relationshipType = relationshipType;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}