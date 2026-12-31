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

import com.dramatime.backend.news.dto.NewsTranslationResponse;

import com.dramatime.backend.news.dto.CreateNewsTranslationRequest;

import com.dramatime.backend.news.dto.UpdateNewsTranslationRequest;

@WebMvcTest(NewsTranslationController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class NewsTranslationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NewsTranslationService newsTranslationService;

    @Test
    void getTranslations_shouldReturnOk() throws Exception {
        UUID newsId = UUID.randomUUID();

        when(newsTranslationService.getTranslations(newsId))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/news/{newsId}/translations", newsId))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(newsTranslationService).getTranslations(newsId);
    }

    @Test
    void getTranslation_shouldReturnOk() throws Exception {
        UUID newsId = UUID.randomUUID();

        NewsTranslationResponse response = mock(NewsTranslationResponse.class);

        when(newsTranslationService.getTranslation(newsId, "ar"))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/news/{newsId}/translations/{languageCode}",
                        newsId, "ar"))
                .andExpect(status().isOk());

        verify(newsTranslationService).getTranslation(newsId, "ar");
    }

    @Test
    void getTranslation_shouldReturnNotFoundWhenTranslationDoesNotExist() throws Exception {
        UUID newsId = UUID.randomUUID();

        when(newsTranslationService.getTranslation(newsId, "ar"))
                .thenThrow(new NewsTranslationNotFoundException(
                        "Translation not found"
                ));

        mockMvc.perform(get("/api/v1/news/{newsId}/translations/{languageCode}",
                        newsId, "ar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Translation not found"));

        verify(newsTranslationService).getTranslation(newsId, "ar");
    }

    @Test
    void createTranslation_shouldReturnCreated() throws Exception {
        UUID newsId = UUID.randomUUID();

        NewsTranslationResponse response = mock(NewsTranslationResponse.class);

        when(newsTranslationService.createTranslation(
                eq(newsId), any(CreateNewsTranslationRequest.class)
        )).thenReturn(response);

        mockMvc.perform(post("/api/v1/news/{newsId}/translations", newsId)
                        .contentType("application/json")
                        .content("""
                            {
                                "languageCode": "ar",
                                "title": "عنوان الخبر",
                                "slug": "news-title",
                                "excerpt": "ملخص الخبر",
                                "content": "محتوى الخبر"
                            }
                            """))
                .andExpect(status().isCreated());

        verify(newsTranslationService).createTranslation(
                eq(newsId), any(CreateNewsTranslationRequest.class)
        );
    }

    @Test
    void createTranslation_shouldReturnBadRequestWhenLanguageIsInvalid() throws Exception {
        UUID newsId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/news/{newsId}/translations", newsId)
                        .contentType("application/json")
                        .content("""
                            {
                                "languageCode": "de",
                                "title": "News title",
                                "slug": "news-title",
                                "excerpt": "News excerpt",
                                "content": "News content"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(newsTranslationService);
    }

    @Test
    void updateTranslation_shouldReturnOk() throws Exception {
        UUID newsId = UUID.randomUUID();

        NewsTranslationResponse response = mock(NewsTranslationResponse.class);

        when(newsTranslationService.updateTranslation(
                eq(newsId), eq("ar"), any(UpdateNewsTranslationRequest.class)
        )).thenReturn(response);

        mockMvc.perform(put("/api/v1/news/{newsId}/translations/{languageCode}",
                        newsId, "ar")
                        .contentType("application/json")
                        .content("""
                            {
                                "title": "عنوان محدث",
                                "slug": "updated-news-title",
                                "excerpt": "ملخص محدث",
                                "content": "محتوى محدث"
                            }
                            """))
                .andExpect(status().isOk());

        verify(newsTranslationService).updateTranslation(
                eq(newsId), eq("ar"), any(UpdateNewsTranslationRequest.class)
        );
    }

    @Test
    void deleteTranslation_shouldReturnNoContent() throws Exception {
        UUID newsId = UUID.randomUUID();

        doNothing().when(newsTranslationService)
                .deleteTranslation(newsId, "ar");

        mockMvc.perform(delete("/api/v1/news/{newsId}/translations/{languageCode}",
                        newsId, "ar"))
                .andExpect(status().isNoContent());

        verify(newsTranslationService).deleteTranslation(newsId, "ar");
    }

    @Test
    void deleteTranslation_shouldReturnNotFoundWhenTranslationDoesNotExist() throws Exception {
        UUID newsId = UUID.randomUUID();

        doThrow(new NewsTranslationNotFoundException(
                "Translation not found"
        )).when(newsTranslationService).deleteTranslation(newsId, "ar");

        mockMvc.perform(delete("/api/v1/news/{newsId}/translations/{languageCode}",
                        newsId, "ar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Translation not found"));

        verify(newsTranslationService).deleteTranslation(newsId, "ar");
    }
}