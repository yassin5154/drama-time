-- =========================================
-- 1. Networks and streaming platforms
-- =========================================

CREATE TABLE networks (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                          name VARCHAR(150) NOT NULL,

                          slug VARCHAR(100) NOT NULL UNIQUE,

                          country_code VARCHAR(2),

                          network_type VARCHAR(30) NOT NULL,

                          logo_url TEXT,
                          website_url TEXT,

                          is_active BOOLEAN NOT NULL DEFAULT TRUE,

                          created_at TIMESTAMP WITH TIME ZONE
                              NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          updated_at TIMESTAMP WITH TIME ZONE
                              NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT chk_network_type
                              CHECK (network_type IN (
                                                      'TV_CHANNEL',
                                                      'STREAMING_PLATFORM',
                                                      'PRODUCTION_COMPANY',
                                                      'OTHER'
                                  ))
);

-- =========================================
-- 2. Network translations
-- =========================================

CREATE TABLE network_translations (
                                      id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                      network_id UUID NOT NULL
                                          REFERENCES networks(id) ON DELETE CASCADE,

                                      language_code VARCHAR(5) NOT NULL,

                                      name VARCHAR(150) NOT NULL,
                                      description TEXT,

                                      created_at TIMESTAMP WITH TIME ZONE
                                          NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                      updated_at TIMESTAMP WITH TIME ZONE
                                          NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                      CONSTRAINT uq_network_language
                                          UNIQUE (network_id, language_code),

                                      CONSTRAINT chk_network_language
                                          CHECK (language_code IN ('ar', 'fr', 'en'))
);

-- =========================================
-- 3. Production networks
-- =========================================

CREATE TABLE production_networks (
                                     production_id UUID NOT NULL
                                         REFERENCES productions(id) ON DELETE CASCADE,

                                     network_id UUID NOT NULL
                                         REFERENCES networks(id) ON DELETE CASCADE,

                                     relationship_type VARCHAR(30) NOT NULL DEFAULT 'BROADCASTER',

                                     created_at TIMESTAMP WITH TIME ZONE
                                         NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     PRIMARY KEY (production_id, network_id),

                                     CONSTRAINT chk_relationship_type
                                         CHECK (relationship_type IN (
                                                                      'BROADCASTER',
                                                                      'STREAMING_PLATFORM',
                                                                      'PRODUCTION_COMPANY',
                                                                      'DISTRIBUTOR',
                                                                      'OTHER'
                                             ))
);

-- =========================================
-- 4. Indexes
-- =========================================

CREATE INDEX idx_networks_country
    ON networks(country_code);

CREATE INDEX idx_networks_type
    ON networks(network_type);

CREATE INDEX idx_network_translations_language
    ON network_translations(language_code);

CREATE INDEX idx_production_networks_network
    ON production_networks(network_id);