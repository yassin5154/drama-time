
package com.dramatime.backend.news;

import com.dramatime.backend.production.Production;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "production_news")
@IdClass(ProductionNewsId.class)
public class ProductionNews {

    @Id
    @Column(name = "production_id", nullable = false)
    private UUID productionId;

    @Id
    @Column(name = "news_id", nullable = false)
    private UUID newsId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("productionId")
    @JoinColumn(name = "production_id", nullable = false)
    private Production production;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("newsId")
    @JoinColumn(name = "news_id", nullable = false)
    private News news;

    protected ProductionNews() {
    }

    public ProductionNews(Production production, News news) {
        this.production = production;
        this.news = news;
        this.productionId = production.getId();
        this.newsId = news.getId();
    }

    public UUID getProductionId() {
        return productionId;
    }

    public UUID getNewsId() {
        return newsId;
    }

    public Production getProduction() {
        return production;
    }

    public News getNews() {
        return news;
    }

}
