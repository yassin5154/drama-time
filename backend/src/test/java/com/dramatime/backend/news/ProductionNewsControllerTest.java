package com.dramatime.backend.news;

import com.dramatime.backend.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.UUID;

@WebMvcTest(ProductionNewsController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ProductionNewsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductionNewsService productionNewsService;

    @Test
    void getNewsByProduction_shouldReturnOk() throws Exception {
        UUID productionId = UUID.randomUUID();

        when(productionNewsService.getNewsByProduction(productionId))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/productions/{productionId}/news", productionId))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(productionNewsService).getNewsByProduction(productionId);
    }

    @Test
    void linkNewsToProduction_shouldReturnCreated() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID newsId = UUID.randomUUID();

        doNothing().when(productionNewsService)
                .linkNewsToProduction(productionId, newsId);

        mockMvc.perform(post("/api/v1/productions/{productionId}/news/{newsId}",
                        productionId, newsId))
                .andExpect(status().isCreated());

        verify(productionNewsService)
                .linkNewsToProduction(productionId, newsId);
    }

    @Test
    void unlinkNewsFromProduction_shouldReturnNoContent() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID newsId = UUID.randomUUID();

        doNothing().when(productionNewsService)
                .unlinkNewsFromProduction(productionId, newsId);

        mockMvc.perform(delete("/api/v1/productions/{productionId}/news/{newsId}",
                        productionId, newsId))
                .andExpect(status().isNoContent());

        verify(productionNewsService)
                .unlinkNewsFromProduction(productionId, newsId);
    }

    @Test
    void unlinkNewsFromProduction_shouldReturnNotFoundWhenAssociationDoesNotExist() throws Exception {
        UUID productionId = UUID.randomUUID();
        UUID newsId = UUID.randomUUID();

        doThrow(new ProductionNewsNotFoundException(
                "Production-news association not found"
        )).when(productionNewsService)
                .unlinkNewsFromProduction(productionId, newsId);

        mockMvc.perform(delete("/api/v1/productions/{productionId}/news/{newsId}",
                        productionId, newsId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("Production-news association not found"));

        verify(productionNewsService)
                .unlinkNewsFromProduction(productionId, newsId);
    }
}