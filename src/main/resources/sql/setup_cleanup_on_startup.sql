-- ============================================
-- MySQL 启动时自动清理过期数据
-- 每次 MySQL 启动时，自动删除超过 1 天的选题和素材
-- ============================================

-- 1. 删除旧的定时事件
DROP EVENT IF EXISTS evt_clean_old_topics;
DROP EVENT IF EXISTS evt_cleanup_on_startup;

-- 2. 创建清理存储过程
DROP PROCEDURE IF EXISTS cleanup_old_data;
DELIMITER //
CREATE PROCEDURE cleanup_old_data()
BEGIN
    -- 声明变量
    DECLARE deleted_count INT DEFAULT 0;

    -- 删除超过 1 天的选题（关联素材会自动级联删除）
    DELETE FROM topic WHERE created_at < DATE_SUB(NOW(), INTERVAL 1 DAY);
    SET deleted_count = ROW_COUNT();

    -- 记录清理日志
    IF deleted_count > 0 THEN
        INSERT INTO cleanup_log (deleted_topics, remark)
        VALUES (deleted_count, CONCAT('清理时间: ', NOW()));
    END IF;
END //
DELIMITER ;

-- 3. 创建清理日志表（如果不存在）
CREATE TABLE IF NOT EXISTS cleanup_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cleanup_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_topics INT DEFAULT 0,
    remark VARCHAR(200)
) COMMENT='数据清理日志表';

-- 4. 执行一次清理（立即生效）
CALL cleanup_old_data();
