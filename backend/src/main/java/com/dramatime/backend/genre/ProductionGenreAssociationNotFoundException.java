package com.dramatime.backend.genre;

import java.util.UUID;

public class ProductionGenreAssociationNotFoundException
        extends RuntimeException {

    public ProductionGenreAssociationNotFoundException(
            UUID productionId,
            UUID genreId
    ) {
        super("Genre association not found for production "
                + productionId + " and genre " + genreId);
    }
}