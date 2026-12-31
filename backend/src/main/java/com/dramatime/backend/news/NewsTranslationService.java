
package com.dramatime.backend.news;

import com.dramatime.backend.news.dto.CreateNewsTranslationRequest;
import com.dramatime.backend.news.dto.NewsTranslationResponse;
import com.dramatime.backend.news.dto.UpdateNewsTranslationRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NewsTranslationService {


    private final NewsRepository newsRepository;
    private final NewsTranslationRepository newsTranslationRepository;

    public NewsTranslationService(
            NewsRepository newsRepository,
            NewsTranslationRepository newsTranslationRepository
    ) {
        this.newsRepository = newsRepository;
        this.newsTranslationRepository = newsTranslationRepository;
    }


    public NewsTranslationResponse createTranslation(
            UUID newsId,
            CreateNewsTranslationRequest request
    ) {
        News news = newsRepository.findById(newsId)
                .orElseThrow(() -> new NewsNotFoundException(
                        "News not found with id: " + newsId
                ));

        String slug = request.slug().trim().toLowerCase();

        if (newsTranslationRepository.existsByLanguageCodeAndSlug(
                request.languageCode(), slug)) {
            throw new IllegalArgumentException(
                    "News translation slug already exists: " + slug
            );
        }

        NewsTranslation translation = new NewsTranslation();
        translation.setNews(news);
        translation.setLanguageCode(request.languageCode());
        translation.setTitle(request.title().trim());
        translation.setSlug(slug);
        translation.setExcerpt(request.excerpt());
        translation.setContent(request.content());

        NewsTranslation savedTranslation =
                newsTranslationRepository.save(translation);

        return mapToResponse(savedTranslation);
    }


    @Transactional(readOnly = true)
    public NewsTranslationResponse getTranslation(UUID newsId, String languageCode) {
        if (!newsRepository.existsById(newsId)) {
            throw new NewsNotFoundException(
                    "News not found with id: " + newsId
            );
        }

        NewsTranslation translation = newsTranslationRepository
                .findByNewsIdAndLanguageCode(newsId, languageCode)
                .orElseThrow(() -> new NewsTranslationNotFoundException(
                        "Translation not found for news: " + newsId
                                + " and language: " + languageCode
                ));

        return mapToResponse(translation);
    }


    @Transactional(readOnly = true)
    public List<NewsTranslationResponse> getTranslations(UUID newsId) {
        if (!newsRepository.existsById(newsId)) {
            throw new NewsNotFoundException(
                    "News not found with id: " + newsId
            );
        }

        return newsTranslationRepository.findByNewsId(newsId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    public NewsTranslationResponse updateTranslation(
            UUID newsId,
            String languageCode,
            UpdateNewsTranslationRequest request
    ) {
        if (!newsRepository.existsById(newsId)) {
            throw new NewsNotFoundException(
                    "News not found with id: " + newsId
            );
        }

        NewsTranslation translation = newsTranslationRepository
                .findByNewsIdAndLanguageCode(newsId, languageCode)
                .orElseThrow(() -> new NewsTranslationNotFoundException(
                        "Translation not found for news: " + newsId
                                + " and language: " + languageCode
                ));

        String slug = request.slug().trim().toLowerCase();

        newsTranslationRepository.findByLanguageCodeAndSlug(languageCode, slug)
                .filter(existing -> !existing.getId().equals(translation.getId()))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "News translation slug already exists: " + slug
                    );
                });

        translation.setTitle(request.title().trim());
        translation.setSlug(slug);
        translation.setExcerpt(request.excerpt());
        translation.setContent(request.content());

        NewsTranslation updatedTranslation =
                newsTranslationRepository.save(translation);

        return mapToResponse(updatedTranslation);
    }


    public void deleteTranslation(UUID newsId, String languageCode) {
        if (!newsRepository.existsById(newsId)) {
            throw new NewsNotFoundException(
                    "News not found with id: " + newsId
            );
        }

        NewsTranslation translation = newsTranslationRepository
                .findByNewsIdAndLanguageCode(newsId, languageCode)
                .orElseThrow(() -> new NewsTranslationNotFoundException(
                        "Translation not found for news: " + newsId
                                + " and language: " + languageCode
                ));

        newsTranslationRepository.delete(translation);
    }



    private NewsTranslationResponse mapToResponse(NewsTranslation translation) {
        return new NewsTranslationResponse(
                translation.getId(),
                translation.getNews().getId(),
                translation.getLanguageCode(),
                translation.getTitle(),
                translation.getSlug(),
                translation.getExcerpt(),
                translation.getContent(),
                translation.getCreatedAt(),
                translation.getUpdatedAt()
        );
    }



}
