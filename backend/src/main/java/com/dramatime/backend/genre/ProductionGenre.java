package com.dramatime.backend.genre;

import com.dramatime.backend.production.Production;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "production_genres")
public class ProductionGenre {

    @EmbeddedId
    private ProductionGenreId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("productionId")
    @JoinColumn(name = "production_id", nullable = false)
    private Production production;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("genreId")
    @JoinColumn(name = "genre_id", nullable = false)
    private Genre genre;

    protected ProductionGenre() {
    }

    public ProductionGenre(Production production, Genre genre) {
        this.id = new ProductionGenreId(
                production.getId(),
                genre.getId()
        );
        this.production = production;
        this.genre = genre;
    }

    public ProductionGenreId getId() {
        return id;
    }

    public Production getProduction() {
        return production;
    }

    public Genre getGenre() {
        return genre;
    }
}