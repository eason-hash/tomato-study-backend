package com.nxy.tomato.scheduler;

import com.nxy.tomato.common.BlogConstants;
import com.nxy.tomato.common.RedisUtil;
import com.nxy.tomato.entity.ScheduleLog;
import com.nxy.tomato.service.MaterialService;
import com.nxy.tomato.service.ScheduleLogService;
import com.nxy.tomato.service.TopicService;
import com.nxy.tomato.vo.blog.TopicVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class BlogAutoScheduler {

    private final TopicService topicService;
    private final MaterialService materialService;
    private final ScheduleLogService scheduleLogService;
    private final RedisUtil redisUtil;

    @Value("${blog.aihot.fetch-hours-ago:24}")
    private int fetchHoursAgo;

    @Value("${blog.aihot.fetch-take:30}")
    private int fetchTake;

    @Scheduled(cron = "${blog.scheduler.fetch-topics-cron:0 30 8 * * ?}")
    public void fetchDailyTopics() {
        if (redisUtil.isAvailable()) {
            String lockKey = BlogConstants.REDIS_KEY_TASK_LOCK + "fetch_topics";
            Boolean locked = redisUtil.setIfAbsent(lockKey, "1",
                    BlogConstants.TTL_TASK_LOCK, TimeUnit.SECONDS);
            if (Boolean.FALSE.equals(locked)) {
                log.warn("热点抓取任务已在运行，跳过");
                return;
            }
        }

        ScheduleLog jobLog = scheduleLogService.startJob("每日热点抓取", BlogConstants.JOB_TYPE_FETCH_TOPIC);
        try {
            int count = topicService.fetchAndSaveTopics(fetchHoursAgo, fetchTake);
            scheduleLogService.success(jobLog.getId(), count);
            log.info("每日热点抓取完成，入库 {} 条", count);
        } catch (Exception e) {
            log.error("热点抓取失败", e);
            scheduleLogService.fail(jobLog.getId(), e.getMessage());
        }
    }

    @Scheduled(cron = "0 30 9 * * ?")
    public void prepareArticleGeneration() {
        if (redisUtil.isAvailable()) {
            String lockKey = BlogConstants.REDIS_KEY_TASK_LOCK + "prepare_article";
            Boolean locked = redisUtil.setIfAbsent(lockKey, "1",
                    BlogConstants.TTL_TASK_LOCK, TimeUnit.SECONDS);
            if (Boolean.FALSE.equals(locked)) {
                log.warn("文章生成准备任务已在运行，跳过");
                return;
            }
        }

        List<TopicVO> topics = topicService.getPendingTopics();
        log.info("=== 待生成文章的选题 ===");
        for (TopicVO topic : topics) {
            log.info("选题 ID: {}, 标题: {}", topic.getId(), topic.getTitle());
            log.info("请调用 GET /api/articles/prompt/{} 获取写作 prompt", topic.getId());
        }
        log.info("=== 请 Agent 读取 prompt 并执行 khazix-writer skill 生成文章 ===");
    }

    /**
     * 每天 00:00 删除前一天及之前的选题
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void cleanOldTopics() {
        java.time.LocalDate yesterday = java.time.LocalDate.now().minusDays(1);
        String dateStr = yesterday.atStartOfDay().toString();

        ScheduleLog jobLog = scheduleLogService.startJob("清理过期选题", BlogConstants.JOB_TYPE_PUBLISH);
        try {
            int count = topicService.deleteByDateBefore(dateStr);
            scheduleLogService.success(jobLog.getId(), count);
            log.info("清理过期选题完成，删除 {} 条", count);
        } catch (Exception e) {
            log.error("清理过期选题失败", e);
            scheduleLogService.fail(jobLog.getId(), e.getMessage());
        }
    }
}
