-- =========================================
-- 1. Seasons
-- =========================================

CREATE TABLE seasons (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                         production_id UUID NOT NULL
                             REFERENCES productions(id) ON DELETE CASCADE,

                         season_number INTEGER NOT NULL,

                         name VARCHAR(255),

                         description TEXT,

                         release_date DATE,
                         end_date DATE,

                         poster_url TEXT,

                         created_at TIMESTAMP WITH TIME ZONE
                             NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         updated_at TIMESTAMP WITH TIME ZONE
                             NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT uq_production_season
                             UNIQUE (production_id, season_number),

                         CONSTRAINT chk_season_number
                             CHECK (season_number > 0),

                         CONSTRAINT chk_season_dates
                             CHECK (
                                 end_date IS NULL
                                     OR release_date IS NULL
                                     OR end_date >= release_date
                                 )
);

-- =========================================
-- 2. Episodes
-- =========================================

CREATE TABLE episodes (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                          season_id UUID NOT NULL
                              REFERENCES seasons(id) ON DELETE CASCADE,

                          episode_number INTEGER NOT NULL,

                          title VARCHAR(255),

                          description TEXT,

                          air_date DATE,

                          runtime_minutes INTEGER,

                          thumbnail_url TEXT,

                          created_at TIMESTAMP WITH TIME ZONE
                              NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          updated_at TIMESTAMP WITH TIME ZONE
                              NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT uq_season_episode
                              UNIQUE (season_id, episode_number),

                          CONSTRAINT chk_episode_number
                              CHECK (episode_number > 0),

                          CONSTRAINT chk_episode_runtime
                              CHECK (
                                  runtime_minutes IS NULL
                                      OR runtime_minutes > 0
                                  )
);

-- =========================================
-- 3. Indexes
-- =========================================

CREATE INDEX idx_seasons_production
    ON seasons(production_id);

CREATE INDEX idx_episodes_season
    ON episodes(season_id);

CREATE INDEX idx_episodes_air_date
    ON episodes(air_date);