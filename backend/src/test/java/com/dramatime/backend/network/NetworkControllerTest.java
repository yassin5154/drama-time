package com.dramatime.backend.network;

import com.dramatime.backend.exception.GlobalExceptionHandler;
import com.dramatime.backend.network.dto.CreateNetworkRequest;
import com.dramatime.backend.network.dto.UpdateNetworkRequest;
import com.dramatime.backend.network.dto.NetworkResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NetworkController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class NetworkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NetworkService networkService;

    @Test
    void getAllNetworksShouldReturnNetworks() throws Exception {
        NetworkResponse response = new NetworkResponse(
                UUID.randomUUID(),
                "TRT 1",
                "trt-1",
                "TR",
                NetworkType.TV_CHANNEL,
                null,
                null,
                true,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(networkService.getAllNetworks())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/networks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("TRT 1"))
                .andExpect(jsonPath("$[0].slug").value("trt-1"))
                .andExpect(jsonPath("$[0].countryCode").value("TR"))
                .andExpect(jsonPath("$[0].networkType").value("TV_CHANNEL"))
                .andExpect(jsonPath("$[0].active").value(true));

        verify(networkService).getAllNetworks();
    }

    @Test
    void getNetworkByIdShouldReturnNetwork() throws Exception {
        UUID networkId = UUID.randomUUID();

        NetworkResponse response = new NetworkResponse(
                networkId,
                "TRT 1",
                "trt-1",
                "TR",
                NetworkType.TV_CHANNEL,
                null,
                null,
                true,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(networkService.getNetworkById(networkId))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/networks/{id}", networkId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(networkId.toString()))
                .andExpect(jsonPath("$.name").value("TRT 1"))
                .andExpect(jsonPath("$.networkType").value("TV_CHANNEL"));

        verify(networkService).getNetworkById(networkId);
    }

    @Test
    void createNetworkShouldReturnCreatedNetwork() throws Exception {
        UUID networkId = UUID.randomUUID();

        NetworkResponse response = new NetworkResponse(
                networkId,
                "TRT 1",
                "trt-1",
                "TR",
                NetworkType.TV_CHANNEL,
                null,
                null,
                true,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(networkService.createNetwork(any(CreateNetworkRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/networks")
                        .contentType("application/json")
                        .content("""
                            {
                                "name": "TRT 1",
                                "slug": "trt-1",
                                "countryCode": "TR",
                                "networkType": "TV_CHANNEL"
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(networkId.toString()))
                .andExpect(jsonPath("$.name").value("TRT 1"))
                .andExpect(jsonPath("$.slug").value("trt-1"));

        verify(networkService).createNetwork(any(CreateNetworkRequest.class));
    }

    @Test
    void updateNetworkShouldReturnUpdatedNetwork() throws Exception {
        UUID networkId = UUID.randomUUID();

        NetworkResponse response = new NetworkResponse(
                networkId,
                "TRT 1 HD",
                "trt-1-hd",
                "TR",
                NetworkType.TV_CHANNEL,
                null,
                null,
                true,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(networkService.updateNetwork(
                eq(networkId),
                any(UpdateNetworkRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/networks/{id}", networkId)
                        .contentType("application/json")
                        .content("""
                            {
                                "name": "TRT 1 HD",
                                "slug": "trt-1-hd",
                                "countryCode": "TR",
                                "networkType": "TV_CHANNEL"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(networkId.toString()))
                .andExpect(jsonPath("$.name").value("TRT 1 HD"))
                .andExpect(jsonPath("$.slug").value("trt-1-hd"));

        verify(networkService).updateNetwork(
                eq(networkId),
                any(UpdateNetworkRequest.class)
        );
    }

    @Test
    void deleteNetworkShouldReturnNoContent() throws Exception {
        UUID networkId = UUID.randomUUID();

        doNothing().when(networkService).deactivateNetwork(networkId);

        mockMvc.perform(delete("/api/v1/networks/{id}", networkId))
                .andExpect(status().isNoContent());

        verify(networkService).deactivateNetwork(networkId);
    }
}