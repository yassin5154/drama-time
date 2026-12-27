-- =========================================
-- 1. Watchlists
-- =========================================

CREATE TABLE watchlists (
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                            user_id UUID NOT NULL
                                REFERENCES app_users(id) ON DELETE CASCADE,

                            production_id UUID NOT NULL
                                REFERENCES productions(id) ON DELETE CASCADE,

                            created_at TIMESTAMP WITH TIME ZONE
                                NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            CONSTRAINT uq_user_watchlist_production
                                UNIQUE (user_id, production_id)
);

-- =========================================
-- 2. User production viewing status
-- =========================================

CREATE TABLE user_production_status (
                                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                        user_id UUID NOT NULL
                                            REFERENCES app_users(id) ON DELETE CASCADE,

                                        production_id UUID NOT NULL
                                            REFERENCES productions(id) ON DELETE CASCADE,

                                        status VARCHAR(30) NOT NULL DEFAULT 'PLAN_TO_WATCH',

                                        started_at TIMESTAMP WITH TIME ZONE,

                                        completed_at TIMESTAMP WITH TIME ZONE,

                                        updated_at TIMESTAMP WITH TIME ZONE
                                            NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                        CONSTRAINT uq_user_production_status
                                            UNIQUE (user_id, production_id),

                                        CONSTRAINT chk_user_production_status
                                            CHECK (status IN (
                                                              'PLAN_TO_WATCH',
                                                              'WATCHING',
                                                              'COMPLETED',
                                                              'DROPPED'
                                                )),

                                        CONSTRAINT chk_user_production_dates
                                            CHECK (
                                                completed_at IS NULL
                                                    OR started_at IS NULL
                                                    OR completed_at >= started_at
                                                )
);

-- =========================================
-- 3. Indexes
-- =========================================

CREATE INDEX idx_watchlists_user
    ON watchlists(user_id);

CREATE INDEX idx_watchlists_production
    ON watchlists(production_id);

CREATE INDEX idx_user_production_status_user
    ON user_production_status(user_id);

CREATE INDEX idx_user_production_status_production
    ON user_production_status(production_id);

CREATE INDEX idx_user_production_status_status
    ON user_production_status(status);