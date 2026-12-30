package com.dramatime.backend.season;

import java.util.UUID;

public class SeasonNotFoundException extends RuntimeException {

    public SeasonNotFoundException(UUID id) {
        super("Season not found with id: " + id);
    }
}