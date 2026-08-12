-- ============================================
-- 定时事件：隔天自动删除过期选题
-- ============================================

-- 删除旧事件（如果存在）
DROP EVENT IF EXISTS evt_clean_old_topics;

-- 创建事件：每天 00:05 删除前一天及之前的选题
-- 由于外键 ON DELETE CASCADE，关联的素材会自动删除
DELIMITER //
CREATE EVENT evt_clean_old_topics
ON SCHEDULE EVERY 1 DAY
STARTS (TIMESTAMP(CURRENT_DATE) + INTERVAL 1 DAY + INTERVAL 5 MINUTE)
DO
BEGIN
    DELETE FROM topic WHERE created_at < DATE_SUB(NOW(), INTERVAL 1 DAY);
END //
DELIMITER ;

-- 确保事件调度器开启
SET GLOBAL event_scheduler = ON;
