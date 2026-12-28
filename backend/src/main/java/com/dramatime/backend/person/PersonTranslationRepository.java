package com.dramatime.backend.person;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PersonTranslationRepository
        extends JpaRepository<PersonTranslation, UUID> {

    List<PersonTranslation> findByPersonId(UUID personId);

    Optional<PersonTranslation> findByPersonIdAndLanguageCode(
            UUID personId,
            String languageCode
    );

    boolean existsByPersonIdAndLanguageCode(
            UUID personId,
            String languageCode
    );
}