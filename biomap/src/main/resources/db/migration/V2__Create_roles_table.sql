CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE
);

-- 預設角色 --
INSERT INTO roles (name) VALUES 
('ROLE_USER'),
('ROLE_ADMIN'),
('ROLE_MANAGER');

-- Add FK from users.role_id to roles.id after roles table exists
ALTER TABLE users
    ADD CONSTRAINT fk_users_role
    FOREIGN KEY (role_id) REFERENCES roles(id);
