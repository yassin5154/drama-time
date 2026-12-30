package com.dramatime.backend.network;

import com.dramatime.backend.exception.GlobalExceptionHandler;
import com.dramatime.backend.network.dto.NetworkTranslationRequest;
import com.dramatime.backend.network.dto.NetworkTranslationResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NetworkTranslationController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class NetworkTranslationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NetworkTranslationService translationService;

    @Test
    void getTranslationsShouldReturnAllTranslations() throws Exception {
        UUID networkId = UUID.randomUUID();

        NetworkTranslationResponse response = new NetworkTranslationResponse(
                UUID.randomUUID(),
                networkId,
                "ar",
                "القناة الأولى",
                "القناة الوطنية المغربية",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(translationService.getTranslations(networkId))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/networks/{networkId}/translations", networkId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].languageCode").value("ar"))
                .andExpect(jsonPath("$[0].name").value("القناة الأولى"))
                .andExpect(jsonPath("$[0].networkId").value(networkId.toString()));

        verify(translationService).getTranslations(networkId);
    }

    @Test
    void getTranslationShouldReturnTranslation() throws Exception {
        UUID networkId = UUID.randomUUID();

        NetworkTranslationResponse response = new NetworkTranslationResponse(
                UUID.randomUUID(),
                networkId,
                "fr",
                "La Première Chaîne",
                "Chaîne nationale marocaine",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(translationService.getTranslation(networkId, "fr"))
                .thenReturn(response);

        mockMvc.perform(get(
                        "/api/v1/networks/{networkId}/translations/{languageCode}",
                        networkId,
                        "fr"
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.languageCode").value("fr"))
                .andExpect(jsonPath("$.name").value("La Première Chaîne"));

        verify(translationService).getTranslation(networkId, "fr");
    }

    @Test
    void saveTranslationShouldReturnSavedTranslation() throws Exception {
        UUID networkId = UUID.randomUUID();

        NetworkTranslationResponse response = new NetworkTranslationResponse(
                UUID.randomUUID(),
                networkId,
                "ar",
                "القناة الأولى",
                "القناة الوطنية المغربية",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(translationService.saveTranslation(
                eq(networkId),
                any(NetworkTranslationRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/networks/{networkId}/translations", networkId)
                        .contentType("application/json")
                        .content("""
                            {
                                "languageCode": "ar",
                                "name": "القناة الأولى",
                                "description": "القناة الوطنية المغربية"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.languageCode").value("ar"))
                .andExpect(jsonPath("$.name").value("القناة الأولى"));

        verify(translationService).saveTranslation(
                eq(networkId),
                any(NetworkTranslationRequest.class)
        );
    }

    @Test
    void deleteTranslationShouldReturnNoContent() throws Exception {
        UUID networkId = UUID.randomUUID();

        doNothing().when(translationService)
                .deleteTranslation(networkId, "ar");

        mockMvc.perform(delete(
                        "/api/v1/networks/{networkId}/translations/{languageCode}",
                        networkId,
                        "ar"
                ))
                .andExpect(status().isNoContent());

        verify(translationService).deleteTranslation(networkId, "ar");
    }
}