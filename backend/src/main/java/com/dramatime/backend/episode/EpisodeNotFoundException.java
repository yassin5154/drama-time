package com.dramatime.backend.episode;

import java.util.UUID;

public class EpisodeNotFoundException extends RuntimeException {

    public EpisodeNotFoundException(UUID id) {
        super("Episode not found with id: " + id);
    }
}