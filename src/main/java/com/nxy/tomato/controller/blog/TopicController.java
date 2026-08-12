package com.nxy.tomato.controller.blog;

import com.nxy.tomato.common.Result;
import com.nxy.tomato.dto.blog.TopicQueryDTO;
import com.nxy.tomato.service.TopicService;
import com.nxy.tomato.vo.blog.TopicVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    @GetMapping
    public Result<?> list(@Valid TopicQueryDTO query) {
        return Result.success(topicService.page(query));
    }

    @GetMapping("/pending")
    public Result<List<TopicVO>> pending() {
        return Result.success(topicService.getPendingTopics());
    }

    @GetMapping("/{id}")
    public Result<TopicVO> detail(@PathVariable Long id) {
        return Result.success(topicService.getById(id));
    }

    @PostMapping("/fetch")
    public Result<Integer> fetch(@RequestParam(defaultValue = "24") int hoursAgo,
                                  @RequestParam(defaultValue = "30") int take) {
        int count = topicService.fetchAndSaveTopics(hoursAgo, take);
        return Result.success(count);
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        topicService.updateStatus(id, body.get("status"));
        return Result.success(null);
    }

    @PutMapping("/{id}/score")
    public Result<Void> score(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer score = (Integer) body.get("score");
        String remark = (String) body.get("remark");
        topicService.scoreTopic(id, score, remark);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        topicService.delete(id);
        return Result.success(null);
    }

    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        if (ids != null && !ids.isEmpty()) {
            topicService.batchDelete(ids);
        }
        return Result.success(null);
    }
}
