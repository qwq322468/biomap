CREATE TABLE animal_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    scientific_name VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 常見動物分類 --
INSERT INTO animal_categories (name, description, scientific_name) VALUES 
('鳥類', '鳥類', 'Aves'),
('哺乳類', '哺乳動物', 'Mammalia'),
('爬蟲類', '爬蟲動物', 'Reptilia'),
('兩棲類', '兩棲動物', 'Amphibia'),
('魚類', '魚', 'Pisces'),
('昆蟲類', '昆蟲', 'Insecta');

