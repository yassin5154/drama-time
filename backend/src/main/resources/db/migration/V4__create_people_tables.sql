-- =========================================
-- 1. People
-- =========================================

CREATE TABLE people (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                        original_name VARCHAR(255) NOT NULL,

                        birth_date DATE,
                        nationality_code VARCHAR(2),

                        profile_url TEXT,

                        is_active BOOLEAN NOT NULL DEFAULT TRUE,

                        created_at TIMESTAMP WITH TIME ZONE
                                                   NOT NULL DEFAULT CURRENT_TIMESTAMP,

                        updated_at TIMESTAMP WITH TIME ZONE
                                                   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =========================================
-- 2. Person translations
-- =========================================

CREATE TABLE person_translations (
                                     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                     person_id UUID NOT NULL
                                         REFERENCES people(id) ON DELETE CASCADE,

                                     language_code VARCHAR(5) NOT NULL,

                                     name VARCHAR(255) NOT NULL,
                                     biography TEXT,

                                     created_at TIMESTAMP WITH TIME ZONE
                                         NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     updated_at TIMESTAMP WITH TIME ZONE
                                         NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     CONSTRAINT uq_person_language
                                         UNIQUE (person_id, language_code),

                                     CONSTRAINT chk_person_language
                                         CHECK (language_code IN ('ar', 'fr', 'en'))
);

-- =========================================
-- 3. Production credits
-- =========================================

CREATE TABLE production_credits (
                                    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                    production_id UUID NOT NULL
                                        REFERENCES productions(id) ON DELETE CASCADE,

                                    person_id UUID NOT NULL
                                        REFERENCES people(id) ON DELETE CASCADE,

                                    credit_type VARCHAR(30) NOT NULL,

                                    character_name VARCHAR(255),

                                    display_order INTEGER,

                                    created_at TIMESTAMP WITH TIME ZONE
                                        NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                    CONSTRAINT chk_credit_type
                                        CHECK (credit_type IN (
                                                               'MAIN_ROLE',
                                                               'SUPPORTING_ROLE',
                                                               'GUEST_ROLE',
                                                               'DIRECTOR',
                                                               'SCREENWRITER',
                                                               'PRODUCER',
                                                               'OTHER'
                                            )),

                                    CONSTRAINT chk_credit_display_order
                                        CHECK (display_order IS NULL OR display_order >= 0)
);

-- =========================================
-- 4. Indexes
-- =========================================

CREATE INDEX idx_people_original_name
    ON people(original_name);

CREATE INDEX idx_people_nationality
    ON people(nationality_code);

CREATE INDEX idx_person_translations_language
    ON person_translations(language_code);

CREATE INDEX idx_production_credits_production
    ON production_credits(production_id);

CREATE INDEX idx_production_credits_person
    ON production_credits(person_id);

CREATE INDEX idx_production_credits_type
    ON production_credits(credit_type);