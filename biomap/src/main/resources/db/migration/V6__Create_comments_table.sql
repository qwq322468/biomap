CREATE TABLE comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    sighting_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (sighting_id) REFERENCES sightings(id) ON DELETE CASCADE,
    INDEX idx_sighting_id (sighting_id),
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
);

