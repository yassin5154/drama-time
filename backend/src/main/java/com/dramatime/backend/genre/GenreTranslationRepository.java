
package com.dramatime.backend.genre;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GenreTranslationRepository
        extends JpaRepository<GenreTranslation, UUID> {

    List<GenreTranslation> findByGenreId(UUID genreId);

    Optional<GenreTranslation> findByGenreIdAndLanguageCode(
            UUID genreId,
            String languageCode
    );

    boolean existsByGenreIdAndLanguageCode(
            UUID genreId,
            String languageCode
    );
}
