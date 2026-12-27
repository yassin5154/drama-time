-- =========================================
-- 1. News articles
-- =========================================

CREATE TABLE news (
                      id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                      original_language VARCHAR(5) NOT NULL,

                      author_id UUID
                                                   REFERENCES app_users(id) ON DELETE SET NULL,

                      featured_image_url TEXT,

                      status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

                      published_at TIMESTAMP WITH TIME ZONE,

                      created_at TIMESTAMP WITH TIME ZONE
                                                   NOT NULL DEFAULT CURRENT_TIMESTAMP,

                      updated_at TIMESTAMP WITH TIME ZONE
                                                   NOT NULL DEFAULT CURRENT_TIMESTAMP,

                      CONSTRAINT chk_news_language
                          CHECK (original_language IN ('ar', 'fr', 'en')),

                      CONSTRAINT chk_news_status
                          CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED'))
);

-- =========================================
-- 2. News translations
-- =========================================

CREATE TABLE news_translations (
                                   id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                   news_id UUID NOT NULL
                                       REFERENCES news(id) ON DELETE CASCADE,

                                   language_code VARCHAR(5) NOT NULL,

                                   title VARCHAR(255) NOT NULL,

                                   slug VARCHAR(300) NOT NULL,

                                   excerpt TEXT,

                                   content TEXT NOT NULL,

                                   created_at TIMESTAMP WITH TIME ZONE
                                       NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                   updated_at TIMESTAMP WITH TIME ZONE
                                       NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                   CONSTRAINT uq_news_language
                                       UNIQUE (news_id, language_code),

                                   CONSTRAINT uq_news_translation_slug
                                       UNIQUE (language_code, slug),

                                   CONSTRAINT chk_news_translation_language
                                       CHECK (language_code IN ('ar', 'fr', 'en'))
);

-- =========================================
-- 3. Production news relationships
-- =========================================

CREATE TABLE production_news (
                                 production_id UUID NOT NULL
                                     REFERENCES productions(id) ON DELETE CASCADE,

                                 news_id UUID NOT NULL
                                     REFERENCES news(id) ON DELETE CASCADE,

                                 PRIMARY KEY (production_id, news_id)
);

-- =========================================
-- 4. Indexes
-- =========================================

CREATE INDEX idx_news_status
    ON news(status);

CREATE INDEX idx_news_published_at
    ON news(published_at);

CREATE INDEX idx_news_author
    ON news(author_id);

CREATE INDEX idx_news_translations_language
    ON news_translations(language_code);

CREATE INDEX idx_production_news_news
    ON production_news(news_id);