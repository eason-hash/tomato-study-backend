package com.nxy.tomato.service;

import com.nxy.tomato.entity.Task;
import com.nxy.tomato.entity.TaskComment;
import com.nxy.tomato.entity.StudySession;
import com.nxy.tomato.vo.TaskStatsVO;
import java.time.LocalDate;
import java.util.List;

public interface TaskService {

    List<Task> getTasksByDate(Long userId, LocalDate date);

    Task createTask(Long userId, Task task);

    Task updateTask(Long userId, Task task);

    void deleteTask(Long userId, Long taskId);

    Task addStudyTime(Long userId, Long taskId, int seconds);

    List<TaskComment> getComments(Long userId, Long taskId);

    TaskComment addComment(Long userId, TaskComment comment);

    void deleteComment(Long userId, Long commentId);

    /**
     * 获取某用户某天的统计概览
     */
    TaskStatsVO getStatsByDate(Long userId, LocalDate date);
}
