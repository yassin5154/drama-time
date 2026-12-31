package com.dramatime.backend.news;

import com.dramatime.backend.news.dto.CreateNewsTranslationRequest;
import com.dramatime.backend.news.dto.UpdateNewsTranslationRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.dramatime.backend.news.dto.NewsTranslationResponse;
import java.util.Optional;
import java.util.UUID;

import java.util.List;

import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class NewsTranslationServiceTest {

    @Mock
    private NewsRepository newsRepository;

    @Mock
    private NewsTranslationRepository newsTranslationRepository;

    @InjectMocks
    private NewsTranslationService newsTranslationService;

    @Test
    void createTranslation_shouldReturnCreatedTranslation() {
        UUID newsId = UUID.randomUUID();

        News news = new News();

        CreateNewsTranslationRequest request =
                new CreateNewsTranslationRequest(
                        "ar",
                        "عنوان الخبر",
                        "NEWS-TITLE",
                        "ملخص الخبر",
                        "محتوى الخبر"
                );

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.of(news));

        when(newsTranslationRepository.existsByLanguageCodeAndSlug("ar", "news-title"))
                .thenReturn(false);

        when(newsTranslationRepository.save(any(NewsTranslation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NewsTranslationResponse response =
                newsTranslationService.createTranslation(newsId, request);

        assertNotNull(response);
        assertEquals("ar", response.languageCode());
        assertEquals("عنوان الخبر", response.title());
        assertEquals("news-title", response.slug());
        assertEquals("ملخص الخبر", response.excerpt());
        assertEquals("محتوى الخبر", response.content());

        verify(newsRepository).findById(newsId);
        verify(newsTranslationRepository).save(any(NewsTranslation.class));
    }

    @Test
    void createTranslation_shouldThrowExceptionWhenSlugAlreadyExists() {
        UUID newsId = UUID.randomUUID();

        News news = new News();

        CreateNewsTranslationRequest request =
                new CreateNewsTranslationRequest(
                        "ar",
                        "عنوان الخبر",
                        "news-title",
                        "ملخص الخبر",
                        "محتوى الخبر"
                );

        when(newsRepository.findById(newsId))
                .thenReturn(Optional.of(news));

        when(newsTranslationRepository.existsByLanguageCodeAndSlug(
                "ar", "news-title"
        )).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> newsTranslationService.createTranslation(newsId, request)
        );

        verify(newsTranslationRepository, never())
                .save(any(NewsTranslation.class));
    }

    @Test
    void getTranslation_shouldReturnTranslationWhenFound() {
        UUID newsId = UUID.randomUUID();

        News news = new News();

        NewsTranslation translation = new NewsTranslation();
        translation.setNews(news);
        translation.setLanguageCode("fr");
        translation.setTitle("Titre de l'article");
        translation.setSlug("article-title");
        translation.setContent("Contenu de l'article");

        when(newsRepository.existsById(newsId)).thenReturn(true);

        when(newsTranslationRepository.findByNewsIdAndLanguageCode(
                newsId, "fr"
        )).thenReturn(Optional.of(translation));

        NewsTranslationResponse response =
                newsTranslationService.getTranslation(newsId, "fr");

        assertNotNull(response);
        assertEquals("fr", response.languageCode());
        assertEquals("Titre de l'article", response.title());
        assertEquals("article-title", response.slug());
        assertEquals("Contenu de l'article", response.content());

        verify(newsRepository).existsById(newsId);
        verify(newsTranslationRepository)
                .findByNewsIdAndLanguageCode(newsId, "fr");
    }

    @Test
    void getTranslation_shouldThrowExceptionWhenNewsNotFound() {
        UUID newsId = UUID.randomUUID();

        when(newsRepository.existsById(newsId)).thenReturn(false);

        assertThrows(
                NewsNotFoundException.class,
                () -> newsTranslationService.getTranslation(newsId, "fr")
        );

        verify(newsRepository).existsById(newsId);
        verify(newsTranslationRepository, never())
                .findByNewsIdAndLanguageCode(any(), any());
    }

    @Test
    void getTranslation_shouldThrowExceptionWhenTranslationNotFound() {
        UUID newsId = UUID.randomUUID();

        when(newsRepository.existsById(newsId)).thenReturn(true);

        when(newsTranslationRepository.findByNewsIdAndLanguageCode(
                newsId, "fr"
        )).thenReturn(Optional.empty());

        assertThrows(
                NewsTranslationNotFoundException.class,
                () -> newsTranslationService.getTranslation(newsId, "fr")
        );

        verify(newsRepository).existsById(newsId);
        verify(newsTranslationRepository)
                .findByNewsIdAndLanguageCode(newsId, "fr");
    }

    @Test
    void getTranslations_shouldReturnAllTranslationsForNews() {
        UUID newsId = UUID.randomUUID();

        News news = new News();

        NewsTranslation arabic = new NewsTranslation();
        arabic.setNews(news);
        arabic.setLanguageCode("ar");
        arabic.setTitle("عنوان الخبر");

        NewsTranslation english = new NewsTranslation();
        english.setNews(news);
        english.setLanguageCode("en");
        english.setTitle("News title");

        when(newsRepository.existsById(newsId)).thenReturn(true);

        when(newsTranslationRepository.findByNewsId(newsId))
                .thenReturn(List.of(arabic, english));

        List<NewsTranslationResponse> response =
                newsTranslationService.getTranslations(newsId);

        assertEquals(2, response.size());
        assertEquals("ar", response.get(0).languageCode());
        assertEquals("en", response.get(1).languageCode());

        verify(newsRepository).existsById(newsId);
        verify(newsTranslationRepository).findByNewsId(newsId);
    }

    @Test
    void getTranslations_shouldThrowExceptionWhenNewsNotFound() {
        UUID newsId = UUID.randomUUID();

        when(newsRepository.existsById(newsId)).thenReturn(false);

        assertThrows(
                NewsNotFoundException.class,
                () -> newsTranslationService.getTranslations(newsId)
        );

        verify(newsRepository).existsById(newsId);
        verify(newsTranslationRepository, never()).findByNewsId(any());
    }

    @Test
    void updateTranslation_shouldUpdateExistingTranslation() {
        UUID newsId = UUID.randomUUID();

        News news = new News();

        NewsTranslation translation = new NewsTranslation();
        translation.setNews(news);
        translation.setLanguageCode("fr");
        translation.setTitle("Ancien titre");
        translation.setSlug("old-title");
        translation.setContent("Ancien contenu");

        UpdateNewsTranslationRequest request =
                new UpdateNewsTranslationRequest(
                        "Nouveau titre",
                        "NEW-TITLE",
                        "Nouveau résumé",
                        "Nouveau contenu"
                );

        when(newsRepository.existsById(newsId)).thenReturn(true);

        when(newsTranslationRepository.findByNewsIdAndLanguageCode(
                newsId, "fr"
        )).thenReturn(Optional.of(translation));

        when(newsTranslationRepository.findByLanguageCodeAndSlug(
                "fr", "new-title"
        )).thenReturn(Optional.empty());

        when(newsTranslationRepository.save(any(NewsTranslation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NewsTranslationResponse response =
                newsTranslationService.updateTranslation(newsId, "fr", request);

        assertEquals("Nouveau titre", response.title());
        assertEquals("new-title", response.slug());
        assertEquals("Nouveau résumé", response.excerpt());
        assertEquals("Nouveau contenu", response.content());

        verify(newsTranslationRepository).save(translation);
    }

    @Test
    void updateTranslation_shouldThrowExceptionWhenNewsNotFound() {
        UUID newsId = UUID.randomUUID();

        UpdateNewsTranslationRequest request =
                new UpdateNewsTranslationRequest(
                        "Nouveau titre",
                        "new-title",
                        "Résumé",
                        "Contenu"
                );

        when(newsRepository.existsById(newsId)).thenReturn(false);

        assertThrows(
                NewsNotFoundException.class,
                () -> newsTranslationService.updateTranslation(
                        newsId, "fr", request
                )
        );

        verify(newsRepository).existsById(newsId);
        verify(newsTranslationRepository, never())
                .save(any(NewsTranslation.class));
    }

    @Test
    void updateTranslation_shouldThrowExceptionWhenTranslationNotFound() {
        UUID newsId = UUID.randomUUID();

        UpdateNewsTranslationRequest request =
                new UpdateNewsTranslationRequest(
                        "Nouveau titre",
                        "new-title",
                        "Résumé",
                        "Contenu"
                );

        when(newsRepository.existsById(newsId)).thenReturn(true);

        when(newsTranslationRepository.findByNewsIdAndLanguageCode(
                newsId, "fr"
        )).thenReturn(Optional.empty());

        assertThrows(
                NewsTranslationNotFoundException.class,
                () -> newsTranslationService.updateTranslation(
                        newsId, "fr", request
                )
        );

        verify(newsTranslationRepository, never())
                .save(any(NewsTranslation.class));
    }

    @Test
    void updateTranslation_shouldThrowExceptionWhenSlugBelongsToAnotherTranslation() {
        UUID newsId = UUID.randomUUID();

        News news = new News();

        NewsTranslation translation = new NewsTranslation();
        translation.setNews(news);
        translation.setLanguageCode("fr");
        translation.setTitle("Ancien titre");
        translation.setSlug("old-title");

        NewsTranslation anotherTranslation = new NewsTranslation();

        UpdateNewsTranslationRequest request =
                new UpdateNewsTranslationRequest(
                        "Nouveau titre",
                        "existing-title",
                        "Résumé",
                        "Contenu"
                );

        ReflectionTestUtils.setField(
                translation, "id", UUID.randomUUID()
        );

        ReflectionTestUtils.setField(
                anotherTranslation, "id", UUID.randomUUID()
        );

        when(newsRepository.existsById(newsId)).thenReturn(true);

        when(newsTranslationRepository.findByNewsIdAndLanguageCode(
                newsId, "fr"
        )).thenReturn(Optional.of(translation));

        when(newsTranslationRepository.findByLanguageCodeAndSlug(
                "fr", "existing-title"
        )).thenReturn(Optional.of(anotherTranslation));

        assertThrows(
                IllegalArgumentException.class,
                () -> newsTranslationService.updateTranslation(
                        newsId, "fr", request
                )
        );

        verify(newsTranslationRepository, never())
                .save(any(NewsTranslation.class));
    }

    @Test
    void deleteTranslation_shouldDeleteExistingTranslation() {
        UUID newsId = UUID.randomUUID();

        News news = new News();

        NewsTranslation translation = new NewsTranslation();
        translation.setNews(news);
        translation.setLanguageCode("fr");

        when(newsRepository.existsById(newsId)).thenReturn(true);

        when(newsTranslationRepository.findByNewsIdAndLanguageCode(
                newsId, "fr"
        )).thenReturn(Optional.of(translation));

        newsTranslationService.deleteTranslation(newsId, "fr");

        verify(newsRepository).existsById(newsId);
        verify(newsTranslationRepository)
                .delete(translation);
    }

    @Test
    void deleteTranslation_shouldThrowExceptionWhenNewsNotFound() {
        UUID newsId = UUID.randomUUID();

        when(newsRepository.existsById(newsId)).thenReturn(false);

        assertThrows(
                NewsNotFoundException.class,
                () -> newsTranslationService.deleteTranslation(newsId, "fr")
        );

        verify(newsRepository).existsById(newsId);
        verify(newsTranslationRepository, never())
                .delete(any(NewsTranslation.class));
    }

    @Test
    void deleteTranslation_shouldThrowExceptionWhenTranslationNotFound() {
        UUID newsId = UUID.randomUUID();

        when(newsRepository.existsById(newsId)).thenReturn(true);

        when(newsTranslationRepository.findByNewsIdAndLanguageCode(
                newsId, "fr"
        )).thenReturn(Optional.empty());

        assertThrows(
                NewsTranslationNotFoundException.class,
                () -> newsTranslationService.deleteTranslation(newsId, "fr")
        );

        verify(newsTranslationRepository, never())
                .delete(any(NewsTranslation.class));
    }
}