-- ============================================
-- task 表新增字段：时间段、优先级（sort_order 已存在）
-- ============================================

-- 添加时间段字段（morning/noon/afternoon）
ALTER TABLE task ADD COLUMN time_slot VARCHAR(20) DEFAULT 'morning' COMMENT '时间段：morning/noon/afternoon';

-- 添加优先级字段
ALTER TABLE task ADD COLUMN priority TINYINT DEFAULT 0 COMMENT '优先级：0=普通, 1=重要, 2=紧急';

-- 创建索引
CREATE INDEX idx_task_date_slot ON task(record_date, time_slot, sort_order);
