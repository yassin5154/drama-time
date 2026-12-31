
package com.dramatime.backend.news;

import com.dramatime.backend.news.dto.CreateNewsRequest;
import com.dramatime.backend.news.dto.NewsResponse;
import com.dramatime.backend.news.dto.UpdateNewsRequest;
import com.dramatime.backend.news.dto.UpdateNewsStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/news")
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NewsResponse createNews(
            @Valid @RequestBody CreateNewsRequest request
    ) {
        return newsService.createNews(request);
    }

    @GetMapping
    public List<NewsResponse> getAllNews() {
        return newsService.getAllNews();
    }

    @GetMapping("/{id}")
    public NewsResponse getNewsById(@PathVariable UUID id) {
        return newsService.getNewsById(id);
    }

    @PutMapping("/{id}")
    public NewsResponse updateNews(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateNewsRequest request
    ) {
        return newsService.updateNews(id, request);
    }

    @PatchMapping("/{id}/status")
    public NewsResponse updateNewsStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateNewsStatusRequest request
    ) {
        return newsService.updateNewsStatus(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNews(@PathVariable UUID id) {
        newsService.deleteNews(id);
    }


}
