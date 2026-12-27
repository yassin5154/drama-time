-- =========================================
-- 1. Genres
-- =========================================

CREATE TABLE genres (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                        slug VARCHAR(100) NOT NULL UNIQUE,

                        created_at TIMESTAMP WITH TIME ZONE
                                          NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =========================================
-- 2. Genre translations
-- =========================================

CREATE TABLE genre_translations (
                                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                    genre_id UUID NOT NULL
                                        REFERENCES genres(id) ON DELETE CASCADE,

                                    language_code VARCHAR(5) NOT NULL,

                                    name VARCHAR(100) NOT NULL,

                                    created_at TIMESTAMP WITH TIME ZONE
                                        NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                    CONSTRAINT uq_genre_language
                                        UNIQUE (genre_id, language_code),

                                    CONSTRAINT chk_genre_language
                                        CHECK (language_code IN ('ar', 'fr', 'en'))
);

-- =========================================
-- 3. Production genres
-- =========================================

CREATE TABLE production_genres (
                                   production_id UUID NOT NULL
                                       REFERENCES productions(id) ON DELETE CASCADE,

                                   genre_id UUID NOT NULL
                                       REFERENCES genres(id) ON DELETE CASCADE,

                                   PRIMARY KEY (production_id, genre_id)
);

-- =========================================
-- 4. Indexes
-- =========================================

CREATE INDEX idx_genre_translations_language
    ON genre_translations(language_code);

CREATE INDEX idx_production_genres_genre
    ON production_genres(genre_id);