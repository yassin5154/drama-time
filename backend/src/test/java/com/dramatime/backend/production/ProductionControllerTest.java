package com.dramatime.backend.production;

import com.dramatime.backend.production.dto.ProductionResponse;
import com.dramatime.backend.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.dramatime.backend.person.ProductionCreditService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.mockito.Mockito.when;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.ArgumentMatchers.eq;

import static org.mockito.Mockito.doNothing;

import org.springframework.data.domain.Pageable;

import com.dramatime.backend.production.dto.ProductionTranslationRequest;
import com.dramatime.backend.production.dto.ProductionTranslationResponse;
import java.time.OffsetDateTime;
import java.util.List;


@WebMvcTest(ProductionController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ProductionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductionService productionService;

    @MockitoBean
    private ProductionCreditService productionCreditService;

    @MockitoBean
    private ProductionTranslationService productionTranslationService;


    @Test
    void getAllProductions_shouldReturn200() throws Exception {

        when(productionService.getAllProductions(
                PageRequest.of(0, 10)
        )).thenReturn(Page.empty(PageRequest.of(0, 10)));

        mockMvc.perform(get("/api/v1/productions"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void getProductionById_shouldReturn200() throws Exception {

        UUID id = UUID.fromString(
                "31b373f9-97ad-4a07-9c86-65f48e6ff076"
        );

        ProductionResponse response = new ProductionResponse(
                id,
                ProductionType.SERIES,
                ProductionStatus.ONGOING,
                "Test Series",
                null,
                null,
                null,
                null,
                "tr",
                "TR"
        );

        when(productionService.getProductionById(id))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/productions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.originalTitle").value("Test Series"))
                .andExpect(jsonPath("$.type").value("SERIES"))
                .andExpect(jsonPath("$.status").value("ONGOING"))
                .andExpect(jsonPath("$.countryCode").value("TR"));
    }

    @Test
    void createProduction_shouldReturn201() throws Exception {

        UUID id = UUID.randomUUID();

        ProductionResponse response = new ProductionResponse(
                id,
                ProductionType.SERIES,
                ProductionStatus.UPCOMING,
                "Test Series",
                null,
                null,
                null,
                null,
                "tr",
                "TR"
        );

        when(productionService.createProduction(any()))
                .thenReturn(response);

        String requestBody = """
            {
                "type": "SERIES",
                "status": "UPCOMING",
                "originalTitle": "Test Series",
                "originalLanguage": "tr",
                "countryCode": "TR"
            }
            """;

        mockMvc.perform(post("/api/v1/productions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.originalTitle").value("Test Series"))
                .andExpect(jsonPath("$.type").value("SERIES"));
    }

    @Test
    void createProduction_withInvalidRequest_shouldReturn400() throws Exception {

        String requestBody = """
            {
                "originalTitle": ""
            }
            """;

        mockMvc.perform(post("/api/v1/productions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.type").exists())
                .andExpect(jsonPath("$.errors.originalTitle").exists())
                .andExpect(jsonPath("$.errors.status").exists());
    }

    @Test
    void updateProduction_shouldReturn200() throws Exception {

        UUID id = UUID.randomUUID();

        ProductionResponse response = new ProductionResponse(
                id,
                ProductionType.SERIES,
                ProductionStatus.ONGOING,
                "Updated Test Series",
                null,
                null,
                null,
                null,
                "tr",
                "TR"
        );

        when(productionService.updateProduction(
                eq(id), any()
        )).thenReturn(response);

        String requestBody = """
            {
                "type": "SERIES",
                "status": "ONGOING",
                "originalTitle": "Updated Test Series",
                "originalLanguage": "tr",
                "countryCode": "TR"
            }
            """;

        mockMvc.perform(put("/api/v1/productions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.originalTitle")
                        .value("Updated Test Series"))
                .andExpect(jsonPath("$.status").value("ONGOING"));
    }

    @Test
    void deleteProduction_shouldReturn204() throws Exception {

        UUID id = UUID.randomUUID();

        doNothing().when(productionService).deleteProduction(id);

        mockMvc.perform(delete("/api/v1/productions/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void searchProductions_shouldReturn200() throws Exception {

        when(productionService.searchProductions(
                eq("esref"),
                any(Pageable.class)
        )).thenReturn(Page.empty(PageRequest.of(0, 10)));

        mockMvc.perform(get("/api/v1/productions/search")
                        .param("query", "esref"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void filterProductions_shouldReturn200() throws Exception {

        when(productionService.filterProductions(
                ProductionType.SERIES,
                ProductionStatus.ONGOING,
                "TR",
                PageRequest.of(0, 10)
        )).thenReturn(Page.empty(PageRequest.of(0, 10)));

        mockMvc.perform(get("/api/v1/productions/filter")
                        .param("type", "SERIES")
                        .param("status", "ONGOING")
                        .param("countryCode", "TR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void searchProductions_withBlankQuery_shouldReturn400() throws Exception {

        mockMvc.perform(get("/api/v1/productions/search")
                        .param("query", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message")
                        .value("Invalid request parameters"));
    }

    @Test
    void createProductionTranslation_shouldReturn201() throws Exception {

        UUID productionId = UUID.randomUUID();
        UUID translationId = UUID.randomUUID();

        ProductionTranslationResponse response = new ProductionTranslationResponse(
                translationId,
                productionId,
                "ar",
                "مسلسل تجريبي",
                "وصف المسلسل",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(productionTranslationService.createTranslation(
                eq(productionId),
                any(ProductionTranslationRequest.class)
        )).thenReturn(response);

        String requestBody = """
        {
            "languageCode": "ar",
            "title": "مسلسل تجريبي",
            "description": "وصف المسلسل"
        }
        """;

        mockMvc.perform(post("/api/v1/productions/{id}/translations", productionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(translationId.toString()))
                .andExpect(jsonPath("$.productionId").value(productionId.toString()))
                .andExpect(jsonPath("$.languageCode").value("ar"))
                .andExpect(jsonPath("$.title").value("مسلسل تجريبي"))
                .andExpect(jsonPath("$.description").value("وصف المسلسل"));
    }


    @Test
    void getProductionTranslations_shouldReturn200() throws Exception {

        UUID productionId = UUID.randomUUID();

        List<ProductionTranslationResponse> responses = List.of(
                new ProductionTranslationResponse(
                        UUID.randomUUID(), productionId, "ar",
                        "مسلسل تجريبي", "وصف عربي",
                        OffsetDateTime.now(), OffsetDateTime.now()
                ),
                new ProductionTranslationResponse(
                        UUID.randomUUID(), productionId, "fr",
                        "Série de test", "Description française",
                        OffsetDateTime.now(), OffsetDateTime.now()
                )
        );

        when(productionTranslationService.getTranslations(productionId))
                .thenReturn(responses);

        mockMvc.perform(get(
                        "/api/v1/productions/{id}/translations",
                        productionId
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].languageCode").value("ar"))
                .andExpect(jsonPath("$[1].languageCode").value("fr"));
    }

    @Test
    void getProductionTranslation_shouldReturn200() throws Exception {

        UUID productionId = UUID.randomUUID();
        UUID translationId = UUID.randomUUID();

        ProductionTranslationResponse response = new ProductionTranslationResponse(
                translationId,
                productionId,
                "fr",
                "Série de test",
                "Description française",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(productionTranslationService.getTranslation(productionId, "fr"))
                .thenReturn(response);

        mockMvc.perform(get(
                        "/api/v1/productions/{id}/translations/{languageCode}",
                        productionId,
                        "fr"
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(translationId.toString()))
                .andExpect(jsonPath("$.languageCode").value("fr"))
                .andExpect(jsonPath("$.title").value("Série de test"));
    }

    @Test
    void updateProductionTranslation_shouldReturn200() throws Exception {

        UUID productionId = UUID.randomUUID();
        UUID translationId = UUID.randomUUID();

        ProductionTranslationResponse response = new ProductionTranslationResponse(
                translationId,
                productionId,
                "fr",
                "Série mise à jour",
                "Description mise à jour",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(productionTranslationService.updateTranslation(
                eq(productionId),
                eq("fr"),
                any(ProductionTranslationRequest.class)
        )).thenReturn(response);

        String requestBody = """
        {
            "languageCode": "fr",
            "title": "Série mise à jour",
            "description": "Description mise à jour"
        }
        """;

        mockMvc.perform(put(
                        "/api/v1/productions/{id}/translations/{languageCode}",
                        productionId,
                        "fr"
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.languageCode").value("fr"))
                .andExpect(jsonPath("$.title").value("Série mise à jour"))
                .andExpect(jsonPath("$.description").value("Description mise à jour"));
    }

    @Test
    void deleteProductionTranslation_shouldReturn204() throws Exception {

        UUID productionId = UUID.randomUUID();

        doNothing().when(productionTranslationService)
                .deleteTranslation(productionId, "ar");

        mockMvc.perform(delete(
                        "/api/v1/productions/{id}/translations/{languageCode}",
                        productionId,
                        "ar"
                ))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void createProductionTranslation_withInvalidRequest_shouldReturn400() throws Exception {

        UUID productionId = UUID.randomUUID();

        String requestBody = """
        {
            "languageCode": "de",
            "title": "",
            "description": "Invalid translation"
        }
        """;

        mockMvc.perform(post(
                        "/api/v1/productions/{id}/translations",
                        productionId
                )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.languageCode").exists())
                .andExpect(jsonPath("$.errors.title").exists());
    }

}