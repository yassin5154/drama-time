-- =========================================
-- 1. Production ratings
-- =========================================

CREATE TABLE ratings (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                         production_id UUID NOT NULL
                             REFERENCES productions(id) ON DELETE CASCADE,

                         broadcast_date DATE NOT NULL,

                         category VARCHAR(10) NOT NULL,

                         rating_value NUMERIC(6, 3) NOT NULL,

                         share_value NUMERIC(6, 3),

                         weekly_rank INTEGER,

                         source VARCHAR(150),

                         created_at TIMESTAMP WITH TIME ZONE
                             NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT chk_rating_category
                             CHECK (category IN ('TOTAL', 'AB', 'ABC1')),

                         CONSTRAINT chk_rating_value
                             CHECK (rating_value >= 0),

                         CONSTRAINT chk_share_value
                             CHECK (
                                 share_value IS NULL
                                     OR share_value BETWEEN 0 AND 100
                                 ),

                         CONSTRAINT chk_weekly_rank
                             CHECK (weekly_rank IS NULL OR weekly_rank > 0),

                         CONSTRAINT uq_production_rating_date_category
                             UNIQUE (production_id, broadcast_date, category)
);

-- =========================================
-- 2. Indexes
-- =========================================

CREATE INDEX idx_ratings_production
    ON ratings(production_id);

CREATE INDEX idx_ratings_broadcast_date
    ON ratings(broadcast_date);

CREATE INDEX idx_ratings_category
    ON ratings(category);