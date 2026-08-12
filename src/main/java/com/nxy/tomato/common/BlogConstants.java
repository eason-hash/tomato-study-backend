package com.nxy.tomato.common;

/**
 * AI 写作模块常量
 */
public class BlogConstants {

    // ==================== Redis Key 前缀 ====================
    public static final String REDIS_KEY_AIHOT_CACHE = "blog:aihot:cache:";
    public static final String REDIS_KEY_TOPIC_DEDUP = "blog:topic:dedup";
    public static final String REDIS_KEY_TASK_LOCK = "blog:task:lock:";
    public static final String REDIS_KEY_AIHOT_COUNT = "blog:aihot:count";

    // ==================== Redis TTL (秒) ====================
    public static final long TTL_AIHOT_CACHE = 3600;
    public static final long TTL_TOPIC_DEDUP = 604800;
    public static final long TTL_TASK_LOCK = 300;
    public static final long TTL_AIHOT_COUNT = 60;

    // ==================== 任务类型 ====================
    public static final String JOB_TYPE_FETCH_TOPIC = "fetch_topic";
    public static final String JOB_TYPE_GENERATE_ARTICLE = "generate_article";
    public static final String JOB_TYPE_PUBLISH = "publish";

    // ==================== 选题状态 ====================
    public static final int TOPIC_STATUS_PENDING = 0;
    public static final int TOPIC_STATUS_MATERIAL_COLLECTED = 1;
    public static final int TOPIC_STATUS_ARTICLE_GENERATED = 2;
    public static final int TOPIC_STATUS_PUBLISHED = 3;
    public static final int TOPIC_STATUS_DISCARDED = 4;

    // ==================== 文章状态 ====================
    public static final int ARTICLE_STATUS_DRAFT = 0;
    public static final int ARTICLE_STATUS_PENDING_REVIEW = 1;
    public static final int ARTICLE_STATUS_REVIEWED = 2;
    public static final int ARTICLE_STATUS_PUBLISHED = 3;

    private BlogConstants() {
    }
}
