package com.dramatime.backend.network;

import com.dramatime.backend.exception.GlobalExceptionHandler;
import com.dramatime.backend.network.dto.NetworkRelationshipRequest;
import com.dramatime.backend.network.dto.ProductionNetworkResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

@WebMvcTest(ProductionNetworkController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ProductionNetworkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductionNetworkService productionNetworkService;

    @Test
    void assignNetworkShouldReturnCreatedAssociation() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID networkId = UUID.randomUUID();

        ProductionNetworkResponse response = new ProductionNetworkResponse(
                productionId,
                networkId,
                NetworkRelationshipType.BROADCASTER,
                OffsetDateTime.now()
        );

        when(productionNetworkService.assignNetworkToProduction(
                productionId,
                networkId,
                NetworkRelationshipType.BROADCASTER
        )).thenReturn(response);

        mockMvc.perform(post(
                        "/api/v1/productions/{productionId}/networks/{networkId}",
                        productionId,
                        networkId
                )
                        .contentType("application/json")
                        .content("""
                {
                    "relationshipType": "BROADCASTER"
                }
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productionId").value(productionId.toString()))
                .andExpect(jsonPath("$.networkId").value(networkId.toString()))
                .andExpect(jsonPath("$.relationshipType").value("BROADCASTER"));

        verify(productionNetworkService).assignNetworkToProduction(
                productionId,
                networkId,
                NetworkRelationshipType.BROADCASTER
        );
    }

    @Test
    void getNetworksByProductionShouldReturnNetworks() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID networkId = UUID.randomUUID();

        ProductionNetworkResponse response = new ProductionNetworkResponse(
                productionId,
                networkId,
                NetworkRelationshipType.BROADCASTER,
                OffsetDateTime.now()
        );

        when(productionNetworkService.getNetworksByProduction(productionId))
                .thenReturn(List.of(response));

        mockMvc.perform(get(
                        "/api/v1/productions/{productionId}/networks",
                        productionId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productionId").value(productionId.toString()))
                .andExpect(jsonPath("$[0].networkId").value(networkId.toString()))
                .andExpect(jsonPath("$[0].relationshipType").value("BROADCASTER"));

        verify(productionNetworkService).getNetworksByProduction(productionId);
    }

    @Test
    void getProductionsByNetworkShouldReturnProductions() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID networkId = UUID.randomUUID();

        ProductionNetworkResponse response = new ProductionNetworkResponse(
                productionId,
                networkId,
                NetworkRelationshipType.BROADCASTER,
                OffsetDateTime.now()
        );

        when(productionNetworkService.getProductionsByNetwork(networkId))
                .thenReturn(List.of(response));

        mockMvc.perform(get(
                        "/api/v1/networks/{networkId}/productions",
                        networkId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productionId").value(productionId.toString()))
                .andExpect(jsonPath("$[0].networkId").value(networkId.toString()))
                .andExpect(jsonPath("$[0].relationshipType").value("BROADCASTER"));

        verify(productionNetworkService).getProductionsByNetwork(networkId);
    }

    @Test
    void removeNetworkShouldReturnNoContent() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID networkId = UUID.randomUUID();

        doNothing().when(productionNetworkService)
                .removeNetworkFromProduction(productionId, networkId);

        mockMvc.perform(delete(
                        "/api/v1/productions/{productionId}/networks/{networkId}",
                        productionId,
                        networkId
                ))
                .andExpect(status().isNoContent());

        verify(productionNetworkService)
                .removeNetworkFromProduction(productionId, networkId);
    }
}