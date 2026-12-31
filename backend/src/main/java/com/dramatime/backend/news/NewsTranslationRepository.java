
package com.dramatime.backend.news;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NewsTranslationRepository
        extends JpaRepository<NewsTranslation, UUID> {

    List<NewsTranslation> findByNewsId(UUID newsId);

    Optional<NewsTranslation> findByNewsIdAndLanguageCode(
            UUID newsId,
            String languageCode
    );

    Optional<NewsTranslation> findByLanguageCodeAndSlug(
            String languageCode,
            String slug
    );

    boolean existsByLanguageCodeAndSlug(
            String languageCode,
            String slug
    );
}
