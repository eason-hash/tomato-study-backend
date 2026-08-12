DROP TABLE IF EXISTS note;
RENAME TABLE notes TO note;

-- 或者直接建全新的
-- DROP TABLE IF EXISTS note;
-- CREATE TABLE note (
--     id BIGINT AUTO_INCREMENT PRIMARY KEY,
--     title VARCHAR(200) NOT NULL DEFAULT '无标题',
--     content TEXT NOT NULL DEFAULT '',
--     date DATE NOT NULL,
--     tags VARCHAR(500) DEFAULT '',
--     status VARCHAR(10) DEFAULT 'draft',
--     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
--     updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
--     INDEX idx_date (date),
--     INDEX idx_status (status)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
