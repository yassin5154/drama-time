-- Add the country of origin to productions.
-- Examples: TR (Turkey), KR (South Korea).

ALTER TABLE productions
    ADD COLUMN country_code VARCHAR(2);

-- Index for filtering productions by country.
CREATE INDEX idx_productions_country
    ON productions(country_code);