
package com.dramatime.backend.news;

import com.dramatime.backend.news.dto.CreateNewsTranslationRequest;
import com.dramatime.backend.news.dto.NewsTranslationResponse;
import com.dramatime.backend.news.dto.UpdateNewsTranslationRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/news/{newsId}/translations")
public class NewsTranslationController {

    private final NewsTranslationService newsTranslationService;

    public NewsTranslationController(
            NewsTranslationService newsTranslationService
    ) {
        this.newsTranslationService = newsTranslationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NewsTranslationResponse createTranslation(
            @PathVariable UUID newsId,
            @Valid @RequestBody CreateNewsTranslationRequest request
    ) {
        return newsTranslationService.createTranslation(newsId, request);
    }

    @GetMapping
    public List<NewsTranslationResponse> getTranslations(
            @PathVariable UUID newsId
    ) {
        return newsTranslationService.getTranslations(newsId);
    }

    @GetMapping("/{languageCode}")
    public NewsTranslationResponse getTranslation(
            @PathVariable UUID newsId,
            @PathVariable String languageCode
    ) {
        return newsTranslationService.getTranslation(newsId, languageCode);
    }

    @PutMapping("/{languageCode}")
    public NewsTranslationResponse updateTranslation(
            @PathVariable UUID newsId,
            @PathVariable String languageCode,
            @Valid @RequestBody UpdateNewsTranslationRequest request
    ) {
        return newsTranslationService.updateTranslation(
                newsId,
                languageCode,
                request
        );
    }

    @DeleteMapping("/{languageCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTranslation(
            @PathVariable UUID newsId,
            @PathVariable String languageCode
    ) {
        newsTranslationService.deleteTranslation(newsId, languageCode);
    }

}
