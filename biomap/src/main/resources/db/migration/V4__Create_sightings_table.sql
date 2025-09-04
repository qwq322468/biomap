CREATE TABLE sightings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    species VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    photo_url VARCHAR(500),
    seen_at DATETIME NOT NULL,
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_category (category),
    INDEX idx_seen_at (seen_at),
    INDEX idx_location (latitude, longitude)
);

