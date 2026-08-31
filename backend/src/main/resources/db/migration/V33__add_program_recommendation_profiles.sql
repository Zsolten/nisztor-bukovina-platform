CREATE TABLE tourism_route_base (
    id UUID PRIMARY KEY,
    slug VARCHAR(160) NOT NULL UNIQUE,
    latitude NUMERIC(9, 6) NOT NULL CHECK (latitude BETWEEN -90 AND 90),
    longitude NUMERIC(9, 6) NOT NULL CHECK (longitude BETWEEN -180 AND 180),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE tourism_route_base_translation (
    route_base_id UUID NOT NULL REFERENCES tourism_route_base(id) ON DELETE CASCADE,
    language_code VARCHAR(2) NOT NULL CHECK (language_code IN ('hu', 'ro', 'en')),
    name VARCHAR(220) NOT NULL,
    PRIMARY KEY (route_base_id, language_code)
);

ALTER TABLE attraction
    ADD COLUMN physical_load VARCHAR(16) NOT NULL DEFAULT 'MODERATE'
        CHECK (physical_load IN ('EASY', 'MODERATE', 'HARD')),
    ADD COLUMN recommendable BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE attraction_interest (
    attraction_id UUID NOT NULL REFERENCES attraction(id) ON DELETE CASCADE,
    interest_type VARCHAR(16) NOT NULL
        CHECK (interest_type IN ('HISTORY', 'NATURE', 'CULTURE', 'FAMILY', 'ACTIVE')),
    PRIMARY KEY (attraction_id, interest_type)
);

INSERT INTO tourism_route_base (id, slug, latitude, longitude, active)
VALUES (
    'ed533f9a-d320-57d2-a916-d2371b73408e',
    'nisztor-bukovina-panziok',
    45.823610,
    22.938690,
    TRUE
);

INSERT INTO tourism_route_base_translation (route_base_id, language_code, name)
VALUES
    ('ed533f9a-d320-57d2-a916-d2371b73408e', 'hu', 'Nisztor–Bukovina Panziók'),
    ('ed533f9a-d320-57d2-a916-d2371b73408e', 'ro', 'Pensiunile Nisztor–Bukovina'),
    ('ed533f9a-d320-57d2-a916-d2371b73408e', 'en', 'Nisztor–Bukovina Guesthouses');

UPDATE attraction SET physical_load = 'HARD'
WHERE slug IN ('paring-hegyseg', 'deva-vara');

UPDATE attraction SET physical_load = 'EASY'
WHERE slug IN (
    'oraljaboldogfalvi-reformatus-templom',
    'demsusi-kotemplom',
    'algyogyfurdo',
    'csernakereszturi-tajhaz'
);

INSERT INTO attraction_interest (attraction_id, interest_type)
SELECT id, interest_type
FROM attraction
CROSS JOIN LATERAL (
    SELECT unnest(CASE slug
        WHEN 'paring-hegyseg' THEN ARRAY['NATURE', 'ACTIVE']
        WHEN 'veka-szurdok' THEN ARRAY['NATURE', 'ACTIVE']
        WHEN 'boli-barlang' THEN ARRAY['NATURE', 'ACTIVE', 'FAMILY']
        WHEN 'vajdahunyadi-kastely' THEN ARRAY['HISTORY', 'CULTURE', 'FAMILY']
        WHEN 'oraljaboldogfalvi-reformatus-templom' THEN ARRAY['HISTORY', 'CULTURE']
        WHEN 'demsusi-kotemplom' THEN ARRAY['HISTORY', 'CULTURE']
        WHEN 'deva-vara' THEN ARRAY['HISTORY', 'CULTURE', 'ACTIVE']
        WHEN 'algyogyfurdo' THEN ARRAY['NATURE', 'CULTURE', 'FAMILY']
        WHEN 'gyulafehervar' THEN ARRAY['HISTORY', 'CULTURE', 'FAMILY']
        WHEN 'csernakereszturi-tajhaz' THEN ARRAY['HISTORY', 'CULTURE', 'FAMILY']
        ELSE ARRAY[]::TEXT[]
    END) AS interest_type
) interests;

CREATE INDEX idx_attraction_recommendable ON attraction(active, recommendable);
CREATE INDEX idx_attraction_interest_type ON attraction_interest(interest_type);
