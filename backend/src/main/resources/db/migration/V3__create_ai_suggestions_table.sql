CREATE TABLE ai_suggestions
(
    id UUID PRIMARY KEY,
    sighting_id UUID NOT NULL,
    scientific_name VARCHAR(255) NOT NULL,
    common_name VARCHAR(255),
    confidence DOUBLE PRECISION,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_suggestion_sighting FOREIGN KEY (sighting_id) REFERENCES sightings(id) ON DELETE CASCADE
);

CREATE INDEX idx_ai_suggestions_sighting_id ON ai_suggestions(sighting_id);