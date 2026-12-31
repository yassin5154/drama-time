
package com.dramatime.backend.news;

import com.dramatime.backend.news.dto.CreateNewsRequest;
import com.dramatime.backend.news.dto.NewsResponse;
import com.dramatime.backend.news.dto.UpdateNewsRequest;
import com.dramatime.backend.news.dto.UpdateNewsStatusRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NewsService {


    private final NewsRepository newsRepository;

    public NewsService(
            NewsRepository newsRepository,
            ProductionNewsRepository productionNewsRepository
    ) {
        this.newsRepository = newsRepository;
    }

    public NewsResponse createNews(CreateNewsRequest request) {
        News news = new News();

        news.setOriginalLanguage(request.originalLanguage());
        news.setAuthorId(request.authorId());
        news.setFeaturedImageUrl(request.featuredImageUrl());

        News savedNews = newsRepository.save(news);

        return mapToResponse(savedNews);
    }

    @Transactional(readOnly = true)
    public NewsResponse getNewsById(UUID id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new NewsNotFoundException(
                        "News not found with id: " + id
                ));

        return mapToResponse(news);
    }

    @Transactional(readOnly = true)
    public List<NewsResponse> getAllNews() {
        return newsRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public NewsResponse updateNews(UUID id, UpdateNewsRequest request) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new NewsNotFoundException(
                        "News not found with id: " + id
                ));

        if (request.originalLanguage() != null) {
            news.setOriginalLanguage(request.originalLanguage());
        }

        if (request.featuredImageUrl() != null) {
            news.setFeaturedImageUrl(request.featuredImageUrl());
        }

        News updatedNews = newsRepository.save(news);

        return mapToResponse(updatedNews);
    }

    public NewsResponse updateNewsStatus(UUID id, UpdateNewsStatusRequest request) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new NewsNotFoundException(
                        "News not found with id: " + id
                ));

        news.setStatus(request.status());

        if (request.status() == NewsStatus.PUBLISHED
                && news.getPublishedAt() == null) {
            news.setPublishedAt(OffsetDateTime.now());
        }

        News updatedNews = newsRepository.save(news);

        return mapToResponse(updatedNews);
    }

    public void deleteNews(UUID id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new NewsNotFoundException(
                        "News not found with id: " + id
                ));

        newsRepository.delete(news);
    }

    private NewsResponse mapToResponse(News news) {
        return new NewsResponse(
                news.getId(),
                news.getOriginalLanguage(),
                news.getAuthorId(),
                news.getFeaturedImageUrl(),
                news.getStatus(),
                news.getPublishedAt(),
                news.getCreatedAt(),
                news.getUpdatedAt()
        );
    }



}
