package com.dramatime.backend.genre;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ProductionGenreId implements Serializable {

    private UUID productionId;
    private UUID genreId;

    public ProductionGenreId() {
    }

    public ProductionGenreId(UUID productionId, UUID genreId) {
        this.productionId = productionId;
        this.genreId = genreId;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof ProductionGenreId that)) return false;

        return Objects.equals(productionId, that.productionId)
                && Objects.equals(genreId, that.genreId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productionId, genreId);
    }
}