-- 番茄学习监督 数据库建表脚本
-- 数据库名：tomato_study
-- 字符集：utf8mb4

CREATE DATABASE IF NOT EXISTS tomato_study 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE tomato_study;

-- 1. 用户表
DROP TABLE IF EXISTS user;
CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    name VARCHAR(50) NOT NULL COMMENT '用户名',
    avatar_url VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- 2. 任务表
DROP TABLE IF EXISTS task;
CREATE TABLE task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(200) NOT NULL COMMENT '任务标题',
    description VARCHAR(500) DEFAULT NULL COMMENT '任务描述',
    completed BOOLEAN DEFAULT FALSE COMMENT '是否完成',
    total_seconds INT DEFAULT 0 COMMENT '累计学习秒数',
    record_date DATE NOT NULL COMMENT '任务日期',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_date (user_id, record_date)
) COMMENT '学习任务表';

-- 3. 学习记录表（每次计时一条记录）
DROP TABLE IF EXISTS study_session;
CREATE TABLE study_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    task_id BIGINT NOT NULL COMMENT '关联任务ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    duration_seconds INT NOT NULL COMMENT '本次学习秒数',
    started_at DATETIME NOT NULL COMMENT '开始时间',
    ended_at DATETIME NOT NULL COMMENT '结束时间',
    record_date DATE NOT NULL COMMENT '学习日期',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_task_date (task_id, record_date),
    INDEX idx_user_date (user_id, record_date)
) COMMENT '学习记录表';

-- 4. 任务评论/小结表
DROP TABLE IF EXISTS task_comment;
CREATE TABLE task_comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    task_id BIGINT NOT NULL COMMENT '关联任务ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    content VARCHAR(500) NOT NULL COMMENT '评论内容',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_task (task_id)
) COMMENT '任务评论表';

-- 插入默认用户
INSERT INTO user (id, name, email) VALUES (1, 'NXY', 'hello@nxy.dev');

-- 5. 简历表
DROP TABLE IF EXISTS resume;
CREATE TABLE resume (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    file_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '磁盘相对路径',
    file_size BIGINT NOT NULL COMMENT '文件大小(字节)',
    content_type VARCHAR(100) NOT NULL COMMENT 'MIME类型',
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    INDEX idx_user (user_id)
) COMMENT '简历表';

-- ============================================
-- AI 写作模块表
-- ============================================

-- 6. 热点选题表
DROP TABLE IF EXISTS topic;
CREATE TABLE topic (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    aihot_id VARCHAR(50) DEFAULT NULL COMMENT 'aihot 原始ID（去重用）',
    title VARCHAR(500) NOT NULL COMMENT '热点标题',
    title_en VARCHAR(500) DEFAULT NULL COMMENT '英文标题',
    summary TEXT DEFAULT NULL COMMENT '热点摘要',
    source VARCHAR(100) DEFAULT NULL COMMENT '来源',
    source_url VARCHAR(1000) DEFAULT NULL COMMENT '原文URL',
    category VARCHAR(50) DEFAULT NULL COMMENT '分类(ai-models/ai-products/industry/paper/tip)',
    published_at DATETIME DEFAULT NULL COMMENT '原始发布时间',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=待处理 1=已采集素材 2=已生成文章 3=已发布 4=已弃用',
    score INT DEFAULT 0 COMMENT '选题评分(agent打分)',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status (status),
    INDEX idx_category (category),
    INDEX idx_aihot_id (aihot_id),
    INDEX idx_published_at (published_at)
) COMMENT='热点选题表';

-- 7. 素材表
DROP TABLE IF EXISTS material;
CREATE TABLE material (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    topic_id BIGINT NOT NULL COMMENT '关联选题ID',
    title VARCHAR(500) NOT NULL COMMENT '素材标题',
    content TEXT DEFAULT NULL COMMENT '素材内容',
    url VARCHAR(1000) DEFAULT NULL COMMENT '素材URL',
    source VARCHAR(100) DEFAULT NULL COMMENT '来源',
    material_type TINYINT DEFAULT 0 COMMENT '类型: 0=原文摘要 1=背景知识 2=相关案例 3=数据',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_topic_id (topic_id),
    CONSTRAINT fk_material_topic FOREIGN KEY (topic_id) REFERENCES topic(id) ON DELETE CASCADE
) COMMENT='素材表';

-- 8. 文章表
DROP TABLE IF EXISTS article;
CREATE TABLE article (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    topic_id BIGINT NOT NULL COMMENT '关联选题ID',
    title VARCHAR(500) NOT NULL COMMENT '文章标题',
    content LONGTEXT NOT NULL COMMENT '文章内容(Markdown)',
    content_html LONGTEXT DEFAULT NULL COMMENT 'HTML版本(用于展示)',
    word_count INT DEFAULT 0 COMMENT '字数',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=草稿 1=待审核 2=已审核 3=已发布',
    quality_score INT DEFAULT 0 COMMENT '质量评分',
    style_version VARCHAR(50) DEFAULT 'khazix-v1' COMMENT '写作风格版本',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_topic_id (topic_id),
    INDEX idx_status (status),
    CONSTRAINT fk_article_topic FOREIGN KEY (topic_id) REFERENCES topic(id) ON DELETE CASCADE
) COMMENT='文章表';

-- 9. 发布记录表
DROP TABLE IF EXISTS publish_record;
CREATE TABLE publish_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    article_id BIGINT NOT NULL COMMENT '关联文章ID',
    platform VARCHAR(50) NOT NULL COMMENT '发布平台(wechat/zhihu/juejin等)',
    platform_article_id VARCHAR(200) DEFAULT NULL COMMENT '平台文章ID',
    platform_url VARCHAR(1000) DEFAULT NULL COMMENT '平台文章URL',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=待发布 1=发布中 2=已发布 3=发布失败',
    published_at DATETIME DEFAULT NULL COMMENT '发布时间',
    error_msg VARCHAR(1000) DEFAULT NULL COMMENT '失败原因',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_article_id (article_id),
    INDEX idx_status (status),
    CONSTRAINT fk_publish_article FOREIGN KEY (article_id) REFERENCES article(id) ON DELETE CASCADE
) COMMENT='发布记录表';

-- 10. 调度日志表
DROP TABLE IF EXISTS schedule_log;
CREATE TABLE schedule_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    job_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    job_type VARCHAR(50) NOT NULL COMMENT '任务类型(fetch_topic/generate_article/publish)',
    status TINYINT DEFAULT 0 COMMENT '状态: 0=运行中 1=成功 2=失败',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    result_count INT DEFAULT 0 COMMENT '处理数量',
    error_msg TEXT DEFAULT NULL COMMENT '错误信息',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_job_type (job_type),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time)
) COMMENT='调度日志表';

-- ============================================
-- 定时事件：隔天自动删除过期选题
-- ============================================

-- 删除旧事件（如果存在）
DROP EVENT IF EXISTS evt_clean_old_topics;

-- 创建事件：每天 00:05 删除前一天及之前的选题
CREATE EVENT evt_clean_old_topics
ON SCHEDULE EVERY 1 DAY
STARTS (TIMESTAMP(CURRENT_DATE) + INTERVAL 1 DAY + INTERVAL 5 MINUTE)
DO
BEGIN
    DELETE FROM topic WHERE created_at < DATE_SUB(NOW(), INTERVAL 1 DAY);
END;

-- 确保事件调度器开启
SET GLOBAL event_scheduler = ON;
