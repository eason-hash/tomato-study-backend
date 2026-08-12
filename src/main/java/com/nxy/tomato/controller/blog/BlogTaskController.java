package com.nxy.tomato.controller.blog;

import com.nxy.tomato.common.Result;
import com.nxy.tomato.entity.ScheduleLog;
import com.nxy.tomato.service.MaterialService;
import com.nxy.tomato.service.ScheduleLogService;
import com.nxy.tomato.service.TopicService;
import com.nxy.tomato.vo.blog.TopicVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blog-tasks")
@RequiredArgsConstructor
public class BlogTaskController {

    private final TopicService topicService;
    private final MaterialService materialService;
    private final ScheduleLogService scheduleLogService;

    @PostMapping("/trigger")
    public Result<Map<String, Object>> triggerPipeline(@RequestParam(defaultValue = "24") int hoursAgo,
                                                        @RequestParam(defaultValue = "30") int take) {
        Map<String, Object> result = new HashMap<>();

        int topicCount = topicService.fetchAndSaveTopics(hoursAgo, take);
        result.put("topicsFetched", topicCount);
        result.put("message", "热点抓取完成。请在素材管理页面选择选题，使用 Claude Code 采集素材。");

        return Result.success(result);
    }

    @GetMapping("/logs")
    public Result<List<ScheduleLog>> logs(@RequestParam(defaultValue = "20") int limit) {
        return Result.success(scheduleLogService.getRecentLogs(limit));
    }

    @PostMapping("/clean-old")
    public Result<Integer> cleanOld() {
        java.time.LocalDate yesterday = java.time.LocalDate.now().minusDays(1);
        String dateStr = yesterday.atStartOfDay().toString();
        int count = topicService.deleteByDateBefore(dateStr);
        return Result.success(count);
    }
}
