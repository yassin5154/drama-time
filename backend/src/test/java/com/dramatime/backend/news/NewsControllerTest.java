package com.dramatime.backend.news;

import com.dramatime.backend.exception.GlobalExceptionHandler;
import com.dramatime.backend.news.dto.CreateNewsRequest;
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

import com.dramatime.backend.news.dto.NewsResponse;
import java.util.UUID;

import com.dramatime.backend.news.dto.UpdateNewsRequest;

import com.dramatime.backend.news.dto.UpdateNewsStatusRequest;

@WebMvcTest(NewsController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class NewsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NewsService newsService;

    @Test
    void getAllNews_shouldReturnOk() throws Exception {
        when(newsService.getAllNews()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/news"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(newsService).getAllNews();
    }

    @Test
    void getNewsById_shouldReturnOk() throws Exception {
        UUID newsId = UUID.randomUUID();

        NewsResponse response = mock(NewsResponse.class);

        when(newsService.getNewsById(newsId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/news/{id}", newsId))
                .andExpect(status().isOk());

        verify(newsService).getNewsById(newsId);
    }

    @Test
    void getNewsById_shouldReturnNotFound() throws Exception {
        UUID newsId = UUID.randomUUID();

        when(newsService.getNewsById(newsId))
                .thenThrow(new NewsNotFoundException(
                        "News not found with id: " + newsId
                ));

        mockMvc.perform(get("/api/v1/news/{id}", newsId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("News not found with id: " + newsId));

        verify(newsService).getNewsById(newsId);
    }

    @Test
    void createNews_shouldReturnCreated() throws Exception {
        NewsResponse response = mock(NewsResponse.class);

        when(newsService.createNews(any(CreateNewsRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/news")
                        .contentType("application/json")
                        .content("""
                            {
                                "originalLanguage": "en"
                            }
                            """))
                .andExpect(status().isCreated());

        verify(newsService).createNews(any(CreateNewsRequest.class));
    }

    @Test
    void createNews_shouldReturnBadRequestWhenLanguageIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/news")
                        .contentType("application/json")
                        .content("""
                            {
                                "originalLanguage": "de"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(newsService);
    }

    @Test
    void updateNews_shouldReturnOk() throws Exception {
        UUID newsId = UUID.randomUUID();

        NewsResponse response = mock(NewsResponse.class);

        when(newsService.updateNews(eq(newsId), any(UpdateNewsRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/v1/news/{id}", newsId)
                        .contentType("application/json")
                        .content("""
                            {
                                "originalLanguage": "fr",
                                "featuredImageUrl": "https://example.com/image.jpg"
                            }
                            """))
                .andExpect(status().isOk());

        verify(newsService).updateNews(eq(newsId), any(UpdateNewsRequest.class));
    }

    @Test
    void updateNewsStatus_shouldReturnOk() throws Exception {
        UUID newsId = UUID.randomUUID();

        NewsResponse response = mock(NewsResponse.class);

        when(newsService.updateNewsStatus(
                eq(newsId), any(UpdateNewsStatusRequest.class)
        )).thenReturn(response);

        mockMvc.perform(patch("/api/v1/news/{id}/status", newsId)
                        .contentType("application/json")
                        .content("""
                            {
                                "status": "PUBLISHED"
                            }
                            """))
                .andExpect(status().isOk());

        verify(newsService).updateNewsStatus(
                eq(newsId), any(UpdateNewsStatusRequest.class)
        );
    }

    @Test
    void updateNewsStatus_shouldReturnBadRequestWhenStatusIsInvalid() throws Exception {
        UUID newsId = UUID.randomUUID();

        mockMvc.perform(patch("/api/v1/news/{id}/status", newsId)
                        .contentType("application/json")
                        .content("""
                            {
                                "status": "INVALID"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(newsService);
    }

    @Test
    void deleteNews_shouldReturnNoContent() throws Exception {
        UUID newsId = UUID.randomUUID();

        doNothing().when(newsService).deleteNews(newsId);

        mockMvc.perform(delete("/api/v1/news/{id}", newsId))
                .andExpect(status().isNoContent());

        verify(newsService).deleteNews(newsId);
    }

    @Test
    void deleteNews_shouldReturnNotFoundWhenNewsDoesNotExist() throws Exception {
        UUID newsId = UUID.randomUUID();

        doThrow(new NewsNotFoundException(
                "News not found with id: " + newsId
        )).when(newsService).deleteNews(newsId);

        mockMvc.perform(delete("/api/v1/news/{id}", newsId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message")
                        .value("News not found with id: " + newsId));

        verify(newsService).deleteNews(newsId);
    }
}