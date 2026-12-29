
package com.dramatime.backend.genre;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GenreRepository extends JpaRepository<Genre, UUID> {

    Optional<Genre> findBySlugIgnoreCase(String slug);

    boolean existsBySlugIgnoreCase(String slug);
}
