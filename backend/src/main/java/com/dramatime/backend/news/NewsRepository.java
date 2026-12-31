
package com.dramatime.backend.news;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NewsRepository extends JpaRepository<News, UUID> {

    List<News> findByStatusOrderByPublishedAtDesc(NewsStatus status);

    List<News> findByOriginalLanguageOrderByCreatedAtDesc(String originalLanguage);

    List<News> findByStatusAndOriginalLanguageOrderByPublishedAtDesc(
            NewsStatus status,
            String originalLanguage
    );
}
