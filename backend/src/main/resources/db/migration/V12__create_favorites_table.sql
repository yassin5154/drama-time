-- =========================================
-- 1. User favorites
-- =========================================

CREATE TABLE favorites (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                           user_id UUID NOT NULL
                               REFERENCES app_users(id) ON DELETE CASCADE,

                           production_id UUID NOT NULL
                               REFERENCES productions(id) ON DELETE CASCADE,

                           created_at TIMESTAMP WITH TIME ZONE
                               NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT uq_user_favorite_production
                               UNIQUE (user_id, production_id)
);

-- =========================================
-- 2. Indexes
-- =========================================

CREATE INDEX idx_favorites_user
    ON favorites(user_id);

CREATE INDEX idx_favorites_production
    ON favorites(production_id);