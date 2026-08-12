-- ============================================
-- 每日任务系统 - 新数据模型
-- Notion 式页面嵌套 + 自由时间块
-- ============================================

-- 1. 页面表（支持无限嵌套）
CREATE TABLE IF NOT EXISTS page (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT NULL COMMENT '父页面 ID，NULL 表示根页面',
    user_id BIGINT NOT NULL DEFAULT 1,
    title VARCHAR(200) NOT NULL,
    icon VARCHAR(10) DEFAULT '📄' COMMENT 'Emoji 图标',
    cover VARCHAR(500) DEFAULT NULL COMMENT '封面图 URL',
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_parent (parent_id),
    INDEX idx_user (user_id),
    FOREIGN KEY (parent_id) REFERENCES page(id) ON DELETE CASCADE
) COMMENT '页面表 - 支持无限嵌套';

-- 2. 任务表
CREATE TABLE IF NOT EXISTS task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    page_id BIGINT NOT NULL COMMENT '所属页面',
    parent_id BIGINT DEFAULT NULL COMMENT '父任务 ID（支持子任务）',
    user_id BIGINT NOT NULL DEFAULT 1,
    title VARCHAR(200) NOT NULL,
    description TEXT DEFAULT NULL,
    completed TINYINT DEFAULT 0,
    priority TINYINT DEFAULT 0 COMMENT '0=无, 1=普通, 2=重要, 3=紧急',
    due_date DATE DEFAULT NULL,
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_page (page_id),
    INDEX idx_parent (parent_id),
    INDEX idx_user_due (user_id, due_date),
    FOREIGN KEY (page_id) REFERENCES page(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_id) REFERENCES task(id) ON DELETE CASCADE
) COMMENT '任务表 - 支持子任务嵌套';

-- 3. 时间块表（自由时间段）
CREATE TABLE IF NOT EXISTS time_block (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT DEFAULT NULL COMMENT '关联任务（可选）',
    user_id BIGINT NOT NULL DEFAULT 1,
    title VARCHAR(200) NOT NULL,
    date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    color VARCHAR(20) DEFAULT '#34c759',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_task (task_id),
    INDEX idx_user_date (user_id, date),
    FOREIGN KEY (task_id) REFERENCES task(id) ON DELETE SET NULL
) COMMENT '时间块表 - 自由时间段';

-- 4. 插入默认根页面
INSERT INTO page (id, parent_id, title, icon, sort_order) VALUES
(1, NULL, '📋 日常任务', '📋', 0),
(2, NULL, '💼 工作', '💼', 1),
(3, NULL, '📚 学习', '📚', 2)
ON DUPLICATE KEY UPDATE id = id;
