
package com.dramatime.backend.news;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ProductionNewsId implements Serializable {

    private UUID productionId;
    private UUID newsId;

    public ProductionNewsId() {
    }

    public ProductionNewsId(UUID productionId, UUID newsId) {
        this.productionId = productionId;
        this.newsId = newsId;
    }

    public UUID getProductionId() {
        return productionId;
    }

    public UUID getNewsId() {
        return newsId;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof ProductionNewsId that)) {
            return false;
        }

        return Objects.equals(productionId, that.productionId)
                && Objects.equals(newsId, that.newsId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productionId, newsId);
    }
}
