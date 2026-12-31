
package com.dramatime.backend.news;

import com.dramatime.backend.news.dto.NewsResponse;
import com.dramatime.backend.production.ProductionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProductionNewsService {


    private final ProductionRepository productionRepository;
    private final NewsRepository newsRepository;
    private final ProductionNewsRepository productionNewsRepository;

    public ProductionNewsService(
            ProductionRepository productionRepository,
            NewsRepository newsRepository,
            ProductionNewsRepository productionNewsRepository
    ) {
        this.productionRepository = productionRepository;
        this.newsRepository = newsRepository;
        this.productionNewsRepository = productionNewsRepository;
    }


    public void linkNewsToProduction(UUID productionId, UUID newsId) {
        var production = productionRepository.findById(productionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Production not found with id: " + productionId
                ));

        News news = newsRepository.findById(newsId)
                .orElseThrow(() -> new NewsNotFoundException(
                        "News not found with id: " + newsId
                ));

        if (productionNewsRepository.existsByProductionIdAndNewsId(
                productionId, newsId)) {
            throw new IllegalArgumentException(
                    "News is already linked to this production"
            );
        }

        ProductionNews association = new ProductionNews(production, news);
        productionNewsRepository.save(association);
    }


    public void unlinkNewsFromProduction(UUID productionId, UUID newsId) {
        ProductionNews association = productionNewsRepository
                .findByProductionIdAndNewsId(productionId, newsId)
                .orElseThrow(() -> new ProductionNewsNotFoundException(
                        "News association not found for production: "
                                + productionId + " and news: " + newsId
                ));

        productionNewsRepository.delete(association);
    }


    @Transactional(readOnly = true)
    public List<NewsResponse> getNewsByProduction(UUID productionId) {
        if (!productionRepository.existsById(productionId)) {
            throw new IllegalArgumentException(
                    "Production not found with id: " + productionId
            );
        }

        return productionNewsRepository.findByProductionId(productionId)
                .stream()
                .map(ProductionNews::getNews)
                .map(this::mapToResponse)
                .toList();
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
