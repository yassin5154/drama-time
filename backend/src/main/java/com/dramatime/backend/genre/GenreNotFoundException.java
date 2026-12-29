package com.dramatime.backend.genre;

import java.util.UUID;

public class GenreNotFoundException extends RuntimeException {

    public GenreNotFoundException(UUID id) {
        super("Genre not found with id: " + id);
    }
}