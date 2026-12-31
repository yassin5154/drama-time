package com.dramatime.backend.news;

import com.dramatime.backend.news.dto.CreateNewsRequest;
import com.dramatime.backend.news.dto.UpdateNewsRequest;
import com.dramatime.backend.news.dto.UpdateNewsStatusRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.dramatime.backend.news.dto.NewsResponse;
import java.util.UUID;

import java.util.Optional;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class NewsServiceTest {

    @Mock
    private NewsRepository newsRepository;

    @InjectMocks
    private NewsService newsService;

    @Test
    void createNews_shouldReturnCreatedNews() {
        CreateNewsRequest request = new CreateNewsRequest(
                "ar",
                UUID.randomUUID(),
                "https://example.com/image.jpg"
        );

        when(newsRepository.save(any(News.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NewsResponse response = newsService.createNews(request);

        assertNotNull(response);
        assertEquals("ar", response.originalLanguage());
        assertEquals(request.authorId(), response.authorId());
        assertEquals(request.featuredImageUrl(), response.featuredImageUrl());
        assertEquals(NewsStatus.DRAFT, response.status());

        verify(newsRepository).save(any(News.class));
    }

    @Test
    void getNewsById_shouldReturnNewsWhenFound() {
        UUID newsId = UUID.randomUUID();

        News news = new News();
        news.setOriginalLanguage("en");
        news.setStatus(NewsStatus.PUBLISHED);

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.of(news));

        NewsResponse response = newsService.getNewsById(newsId);

        assertNotNull(response);
        assertEquals("en", response.originalLanguage());
        assertEquals(NewsStatus.PUBLISHED, response.status());

        verify(newsRepository).findById(newsId);
    }

    @Test
    void getNewsById_shouldThrowExceptionWhenNotFound() {
        UUID newsId = UUID.randomUUID();

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.empty());

        assertThrows(
                NewsNotFoundException.class,
                () -> newsService.getNewsById(newsId)
        );

        verify(newsRepository).findById(newsId);
    }

    @Test
    void getAllNews_shouldReturnAllNews() {
        News firstNews = new News();
        firstNews.setOriginalLanguage("ar");
        firstNews.setStatus(NewsStatus.DRAFT);

        News secondNews = new News();
        secondNews.setOriginalLanguage("en");
        secondNews.setStatus(NewsStatus.PUBLISHED);

        when(newsRepository.findAll())
                .thenReturn(List.of(firstNews, secondNews));

        List<NewsResponse> response = newsService.getAllNews();

        assertEquals(2, response.size());
        assertEquals("ar", response.get(0).originalLanguage());
        assertEquals("en", response.get(1).originalLanguage());

        verify(newsRepository).findAll();
    }

    @Test
    void updateNews_shouldUpdateProvidedFields() {
        UUID newsId = UUID.randomUUID();

        News news = new News();
        news.setOriginalLanguage("ar");
        news.setFeaturedImageUrl("old-image.jpg");

        UpdateNewsRequest request = new UpdateNewsRequest(
                "fr",
                "new-image.jpg"
        );

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.of(news));

        when(newsRepository.save(any(News.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NewsResponse response = newsService.updateNews(newsId, request);

        assertEquals("fr", response.originalLanguage());
        assertEquals("new-image.jpg", response.featuredImageUrl());

        verify(newsRepository).findById(newsId);
        verify(newsRepository).save(news);
    }
    @Test
    void updateNews_shouldThrowExceptionWhenNotFound() {
        UUID newsId = UUID.randomUUID();

        UpdateNewsRequest request = new UpdateNewsRequest(
                "fr",
                "new-image.jpg"
        );

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.empty());

        assertThrows(
                NewsNotFoundException.class,
                () -> newsService.updateNews(newsId, request)
        );

        verify(newsRepository).findById(newsId);
        verify(newsRepository, never()).save(any(News.class));
    }

    @Test
    void updateNewsStatus_shouldUpdateStatusAndSetPublishedAt() {
        UUID newsId = UUID.randomUUID();

        News news = new News();
        news.setOriginalLanguage("ar");
        news.setStatus(NewsStatus.DRAFT);

        UpdateNewsStatusRequest request =
                new UpdateNewsStatusRequest(NewsStatus.PUBLISHED);

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.of(news));

        when(newsRepository.save(any(News.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NewsResponse response = newsService.updateNewsStatus(newsId, request);

        assertEquals(NewsStatus.PUBLISHED, response.status());
        assertNotNull(response.publishedAt());

        verify(newsRepository).findById(newsId);
        verify(newsRepository).save(news);
    }

    @Test
    void updateNewsStatus_shouldThrowExceptionWhenNotFound() {
        UUID newsId = UUID.randomUUID();

        UpdateNewsStatusRequest request =
                new UpdateNewsStatusRequest(NewsStatus.PUBLISHED);

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.empty());

        assertThrows(
                NewsNotFoundException.class,
                () -> newsService.updateNewsStatus(newsId, request)
        );

        verify(newsRepository).findById(newsId);
        verify(newsRepository, never()).save(any(News.class));
    }

    @Test
    void deleteNews_shouldDeleteNewsWhenFound() {
        UUID newsId = UUID.randomUUID();

        News news = new News();

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.of(news));

        newsService.deleteNews(newsId);

        verify(newsRepository).findById(newsId);
        verify(newsRepository).delete(news);
    }

    @Test
    void deleteNews_shouldThrowExceptionWhenNotFound() {
        UUID newsId = UUID.randomUUID();

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.empty());

        assertThrows(
                NewsNotFoundException.class,
                () -> newsService.deleteNews(newsId)
        );

        verify(newsRepository).findById(newsId);
        verify(newsRepository, never()).delete(any(News.class));
    }

}