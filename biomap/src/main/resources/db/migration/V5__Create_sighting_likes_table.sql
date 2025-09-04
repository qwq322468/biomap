CREATE TABLE sighting_likes (
    user_id BIGINT NOT NULL,
    sighting_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, sighting_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (sighting_id) REFERENCES sightings(id) ON DELETE CASCADE,
    INDEX idx_sighting_id (sighting_id),
    INDEX idx_user_id (user_id)
);

