package com.dramatime.backend.network;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import com.dramatime.backend.production.ProductionNotFoundException;

@ExtendWith(MockitoExtension.class)
class ProductionNetworkServiceTest {

    @Mock
    private ProductionRepository productionRepository;

    @Mock
    private NetworkRepository networkRepository;

    @Mock
    private ProductionNetworkRepository productionNetworkRepository;

    @InjectMocks
    private ProductionNetworkService productionNetworkService;

    private Production production;
    private Network network;
    private UUID productionId;
    private UUID networkId;

    @BeforeEach
    void setUp() {
        productionId = UUID.randomUUID();
        networkId = UUID.randomUUID();

        production = mock(Production.class);

        network = new Network();
        ReflectionTestUtils.setField(network, "id", networkId);
        network.setName("TRT 1");
        network.setSlug("trt-1");
        network.setNetworkType(NetworkType.TV_CHANNEL);
        network.setActive(true);
    }

    @Test
    void assignNetworkToProductionShouldSaveAndReturnAssociation() {
        when(production.getId()).thenReturn(productionId);
        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(productionNetworkRepository.existsByProductionIdAndNetworkId(
                productionId, networkId))
                .thenReturn(false);

        when(productionNetworkRepository.saveAndFlush(
                any(ProductionNetwork.class)))
                .thenAnswer(invocation -> {
                    ProductionNetwork saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(
                            saved, "createdAt",
                            java.time.OffsetDateTime.now()
                    );
                    return saved;
                });

        var result = productionNetworkService.assignNetworkToProduction(
                productionId,
                networkId,
                NetworkRelationshipType.BROADCASTER
        );

        assertEquals(productionId, result.productionId());
        assertEquals(networkId, result.networkId());
        assertEquals(NetworkRelationshipType.BROADCASTER, result.relationshipType());

        verify(productionNetworkRepository).saveAndFlush(
                any(ProductionNetwork.class)
        );
    }

    @Test
    void assignNetworkToProductionShouldThrowExceptionWhenProductionNotFound() {
        when(productionRepository.findById(productionId))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductionNotFoundException.class,
                () -> productionNetworkService.assignNetworkToProduction(
                        productionId,
                        networkId,
                        NetworkRelationshipType.BROADCASTER
                )
        );

        verify(networkRepository, never()).findByIdAndActiveTrue(any(UUID.class));
        verify(productionNetworkRepository, never())
                .saveAndFlush(any(ProductionNetwork.class));
    }

    @Test
    void assignNetworkToProductionShouldThrowExceptionWhenNetworkNotFound() {
        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.empty());

        assertThrows(
                NetworkNotFoundException.class,
                () -> productionNetworkService.assignNetworkToProduction(
                        productionId,
                        networkId,
                        NetworkRelationshipType.BROADCASTER
                )
        );

        verify(productionNetworkRepository, never())
                .saveAndFlush(any(ProductionNetwork.class));
    }

    @Test
    void assignNetworkToProductionShouldThrowExceptionWhenAlreadyAssigned() {
        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(productionNetworkRepository.existsByProductionIdAndNetworkId(
                productionId, networkId))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> productionNetworkService.assignNetworkToProduction(
                        productionId,
                        networkId,
                        NetworkRelationshipType.BROADCASTER
                )
        );

        verify(productionNetworkRepository, never())
                .saveAndFlush(any(ProductionNetwork.class));
    }

    @Test
    void getNetworksByProductionShouldReturnAssociations() {
        ProductionNetwork association = mock(ProductionNetwork.class);

        when(association.getProductionId()).thenReturn(productionId);
        when(association.getNetworkId()).thenReturn(networkId);
        when(association.getRelationshipType())
                .thenReturn(NetworkRelationshipType.BROADCASTER);
        when(association.getCreatedAt())
                .thenReturn(java.time.OffsetDateTime.now());

        when(productionRepository.existsById(productionId))
                .thenReturn(true);

        when(productionNetworkRepository.findByProductionId(productionId))
                .thenReturn(java.util.List.of(association));

        var result = productionNetworkService.getNetworksByProduction(productionId);

        assertEquals(1, result.size());
        assertEquals(productionId, result.get(0).productionId());
        assertEquals(networkId, result.get(0).networkId());
        assertEquals(
                NetworkRelationshipType.BROADCASTER,
                result.get(0).relationshipType()
        );
    }

    @Test
    void getNetworksByProductionShouldThrowExceptionWhenProductionNotFound() {
        when(productionRepository.existsById(productionId))
                .thenReturn(false);

        assertThrows(
                ProductionNotFoundException.class,
                () -> productionNetworkService.getNetworksByProduction(productionId)
        );

        verify(productionNetworkRepository, never())
                .findByProductionId(productionId);
    }

    @Test
    void getProductionsByNetworkShouldReturnAssociations() {
        ProductionNetwork association = mock(ProductionNetwork.class);

        when(association.getProductionId()).thenReturn(productionId);
        when(association.getNetworkId()).thenReturn(networkId);
        when(association.getRelationshipType())
                .thenReturn(NetworkRelationshipType.BROADCASTER);
        when(association.getCreatedAt())
                .thenReturn(java.time.OffsetDateTime.now());

        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.of(network));

        when(productionNetworkRepository.findByNetworkId(networkId))
                .thenReturn(java.util.List.of(association));

        var result = productionNetworkService.getProductionsByNetwork(networkId);

        assertEquals(1, result.size());
        assertEquals(productionId, result.get(0).productionId());
        assertEquals(networkId, result.get(0).networkId());
        assertEquals(
                NetworkRelationshipType.BROADCASTER,
                result.get(0).relationshipType()
        );
    }

    @Test
    void getProductionsByNetworkShouldThrowExceptionWhenNetworkNotFound() {
        when(networkRepository.findByIdAndActiveTrue(networkId))
                .thenReturn(Optional.empty());

        assertThrows(
                NetworkNotFoundException.class,
                () -> productionNetworkService.getProductionsByNetwork(networkId)
        );

        verify(productionNetworkRepository, never())
                .findByNetworkId(networkId);
    }

    @Test
    void removeNetworkFromProductionShouldDeleteAssociation() {
        ProductionNetwork association = mock(ProductionNetwork.class);

        ProductionNetworkId associationId =
                new ProductionNetworkId(productionId, networkId);

        when(productionNetworkRepository.findById(associationId))
                .thenReturn(Optional.of(association));

        productionNetworkService.removeNetworkFromProduction(
                productionId,
                networkId
        );

        verify(productionNetworkRepository).delete(association);
    }

    @Test
    void removeNetworkFromProductionShouldThrowExceptionWhenAssociationNotFound() {
        ProductionNetworkId associationId =
                new ProductionNetworkId(productionId, networkId);

        when(productionNetworkRepository.findById(associationId))
                .thenReturn(Optional.empty());

        assertThrows(
                NetworkNotFoundException.class,
                () -> productionNetworkService.removeNetworkFromProduction(
                        productionId,
                        networkId
                )
        );

        verify(productionNetworkRepository, never())
                .delete(any(ProductionNetwork.class));
    }
}