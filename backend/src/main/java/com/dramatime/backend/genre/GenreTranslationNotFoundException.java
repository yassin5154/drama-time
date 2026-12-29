package com.dramatime.backend.genre;

import java.util.UUID;

public class GenreTranslationNotFoundException extends RuntimeException {

    public GenreTranslationNotFoundException(UUID genreId, String languageCode) {
        super("Translation not found for genre " + genreId
                + " and language: " + languageCode);
    }
}