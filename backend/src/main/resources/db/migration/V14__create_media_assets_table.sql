-- =========================================
-- 1. Media assets
-- =========================================

CREATE TABLE media_assets (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                              uploaded_by UUID
                                                       REFERENCES app_users(id) ON DELETE SET NULL,

                              file_name VARCHAR(255) NOT NULL,

                              file_url TEXT NOT NULL,

                              storage_key VARCHAR(500) NOT NULL UNIQUE,

                              media_type VARCHAR(30) NOT NULL,

                              mime_type VARCHAR(100) NOT NULL,

                              file_size BIGINT NOT NULL,

                              created_at TIMESTAMP WITH TIME ZONE
                                                       NOT NULL DEFAULT CURRENT_TIMESTAMP,

                              CONSTRAINT chk_media_type
                                  CHECK (media_type IN (
                                                        'IMAGE',
                                                        'VIDEO',
                                                        'DOCUMENT',
                                                        'OTHER'
                                      )),

                              CONSTRAINT chk_media_file_size
                                  CHECK (file_size > 0)
);

-- =========================================
-- 2. Indexes
-- =========================================

CREATE INDEX idx_media_assets_uploaded_by
    ON media_assets(uploaded_by);

CREATE INDEX idx_media_assets_media_type
    ON media_assets(media_type);

CREATE INDEX idx_media_assets_created_at
    ON media_assets(created_at);