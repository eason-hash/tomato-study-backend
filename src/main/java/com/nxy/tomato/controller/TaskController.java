package com.nxy.tomato.controller;

import com.nxy.tomato.common.Result;
import com.nxy.tomato.dto.StudyTimeDTO;
import com.nxy.tomato.entity.Task;
import com.nxy.tomato.entity.TaskComment;
import com.nxy.tomato.service.TaskService;
import com.nxy.tomato.vo.TaskStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public Result<List<Task>> getTasks(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(taskService.getTasksByDate(1L, date));
    }

    @PostMapping
    public Result<Task> createTask(@RequestBody Task task) {
        return Result.success(taskService.createTask(1L, task));
    }

    @PutMapping("/{id}")
    public Result<Task> updateTask(@PathVariable Long id, @RequestBody Task task) {
        task.setId(id);
        return Result.success(taskService.updateTask(1L, task));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(1L, id);
        return Result.success(null);
    }

    @PostMapping("/study-time")
    public Result<Task> addStudyTime(@RequestBody StudyTimeDTO dto) {
        return Result.success(taskService.addStudyTime(1L, dto.getTaskId(), dto.getSeconds()));
    }

    @GetMapping("/{taskId}/comments")
    public Result<List<TaskComment>> getComments(@PathVariable Long taskId) {
        return Result.success(taskService.getComments(1L, taskId));
    }

    @PostMapping("/comments")
    public Result<TaskComment> addComment(@RequestBody TaskComment comment) {
        return Result.success(taskService.addComment(1L, comment));
    }

    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        taskService.deleteComment(1L, id);
        return Result.success(null);
    }

    /**
     * 获取某天的统计概览
     * GET /api/tasks/stats?date=2026-07-10
     */
    @GetMapping("/stats")
    public Result<TaskStatsVO> getStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(taskService.getStatsByDate(1L, date));
    }
}
