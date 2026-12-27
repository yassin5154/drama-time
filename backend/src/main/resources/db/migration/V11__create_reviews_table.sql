-- =========================================
-- 1. User reviews
-- =========================================

CREATE TABLE reviews (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                         user_id UUID NOT NULL
                             REFERENCES app_users(id) ON DELETE CASCADE,

                         production_id UUID NOT NULL
                             REFERENCES productions(id) ON DELETE CASCADE,

                         score NUMERIC(3, 1) NOT NULL,

                         title VARCHAR(255),

                         content TEXT,

                         status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED',

                         created_at TIMESTAMP WITH TIME ZONE
                             NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         updated_at TIMESTAMP WITH TIME ZONE
                             NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT uq_user_production_review
                             UNIQUE (user_id, production_id),

                         CONSTRAINT chk_review_score
                             CHECK (score BETWEEN 0 AND 10),

                         CONSTRAINT chk_review_status
                             CHECK (status IN ('DRAFT', 'PUBLISHED', 'HIDDEN'))
);

-- =========================================
-- 2. Indexes
-- =========================================

CREATE INDEX idx_reviews_user
    ON reviews(user_id);

CREATE INDEX idx_reviews_production
    ON reviews(production_id);

CREATE INDEX idx_reviews_status
    ON reviews(status);