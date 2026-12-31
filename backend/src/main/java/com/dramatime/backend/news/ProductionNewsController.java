
package com.dramatime.backend.news;

import com.dramatime.backend.news.dto.NewsResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/productions/{productionId}/news")
public class ProductionNewsController {

    private final ProductionNewsService productionNewsService;

    public ProductionNewsController(ProductionNewsService productionNewsService) {
        this.productionNewsService = productionNewsService;
    }

    @GetMapping
    public List<NewsResponse> getNewsByProduction(
            @PathVariable UUID productionId
    ) {
        return productionNewsService.getNewsByProduction(productionId);
    }

    @PostMapping("/{newsId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void linkNewsToProduction(
            @PathVariable UUID productionId,
            @PathVariable UUID newsId
    ) {
        productionNewsService.linkNewsToProduction(productionId, newsId);
    }

    @DeleteMapping("/{newsId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlinkNewsFromProduction(
            @PathVariable UUID productionId,
            @PathVariable UUID newsId
    ) {
        productionNewsService.unlinkNewsFromProduction(productionId, newsId);
    }

}
