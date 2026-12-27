-- =========================================
-- 1. Productions (series and movies)
-- =========================================

CREATE TABLE productions (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                             type VARCHAR(20) NOT NULL,
                             status VARCHAR(20) NOT NULL,

                             original_title VARCHAR(255) NOT NULL,

                             release_date DATE,
                             end_date DATE,

                             poster_url TEXT,
                             backdrop_url TEXT,

                             original_language VARCHAR(10),

                             is_active BOOLEAN NOT NULL DEFAULT TRUE,

                             created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

                             CONSTRAINT chk_production_type
                                 CHECK (type IN ('SERIES', 'MOVIE')),

                             CONSTRAINT chk_production_status
                                 CHECK (status IN (
                                                   'ANNOUNCED',
                                                   'UPCOMING',
                                                   'ONGOING',
                                                   'COMPLETED',
                                                   'CANCELLED'
                                     ))
);

-- =========================================
-- 2. Production translations
-- =========================================

CREATE TABLE production_translations (
                                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                         production_id UUID NOT NULL
                                             REFERENCES productions(id) ON DELETE CASCADE,

                                         language_code VARCHAR(5) NOT NULL,

                                         title VARCHAR(255) NOT NULL,
                                         description TEXT,

                                         created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                         updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                         CONSTRAINT uq_production_language
                                             UNIQUE (production_id, language_code),

                                         CONSTRAINT chk_production_language
                                             CHECK (language_code IN ('ar', 'fr', 'en'))
);

-- =========================================
-- 3. Indexes
-- =========================================

CREATE INDEX idx_productions_type ON productions(type);
CREATE INDEX idx_productions_status ON productions(status);
CREATE INDEX idx_productions_release_date ON productions(release_date);

CREATE INDEX idx_production_translations_language
    ON production_translations(language_code);