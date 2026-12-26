CREATE TABLE sightings
(
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    photo_url     VARCHAR(500) NOT NULL,
    location      VARCHAR(255) NOT NULL,
    latitude      DOUBLE PRECISION,
    longitude     DOUBLE PRECISION,
    sighting_date DATE         NOT NULL,
    notes         TEXT,
    status        VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL,
    updated_at    TIMESTAMP,
    CONSTRAINT fk_sighting_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_sightings_user_id ON sightings(user_id);
CREATE INDEX idx_sightings_status ON sightings(status);
CREATE INDEX     idx_sightings_sighting_date ON sightings(sighting_date);