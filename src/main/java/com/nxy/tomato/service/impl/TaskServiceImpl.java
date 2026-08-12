package com.nxy.tomato.service.impl;

import com.nxy.tomato.entity.Task;
import com.nxy.tomato.entity.TaskComment;
import com.nxy.tomato.entity.StudySession;
import com.nxy.tomato.mapper.TaskCommentMapper;
import com.nxy.tomato.mapper.TaskMapper;
import com.nxy.tomato.mapper.StudySessionMapper;
import com.nxy.tomato.service.TaskService;
import com.nxy.tomato.vo.TaskStatsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskMapper taskMapper;
    private final StudySessionMapper studySessionMapper;
    private final TaskCommentMapper taskCommentMapper;

    @Override
    public List<Task> getTasksByDate(Long userId, LocalDate date) {
        return taskMapper.selectByUserIdAndDate(userId, date);
    }

    @Override
    public Task createTask(Long userId, Task task) {
        task.setUserId(userId);
        task.setCompleted(false);
        task.setTotalSeconds(0);
        if (task.getRecordDate() == null) {
            task.setRecordDate(LocalDate.now());
        }
        taskMapper.insert(task);
        return task;
    }

    @Override
    public Task updateTask(Long userId, Task task) {
        Task exist = taskMapper.selectById(task.getId());
        if (exist == null || !exist.getUserId().equals(userId)) {
            throw new RuntimeException("任务不存在");
        }
        if (task.getTitle() != null) exist.setTitle(task.getTitle());
        if (task.getDescription() != null) exist.setDescription(task.getDescription());
        if (task.getCompleted() != null) exist.setCompleted(task.getCompleted());
        taskMapper.updateById(exist);
        return exist;
    }

    @Override
    public void deleteTask(Long userId, Long taskId) {
        Task exist = taskMapper.selectById(taskId);
        if (exist == null || !exist.getUserId().equals(userId)) {
            throw new RuntimeException("任务不存在");
        }
        taskMapper.deleteById(taskId);
    }

    @Override
    @Transactional
    public Task addStudyTime(Long userId, Long taskId, int seconds) {
        Task exist = taskMapper.selectById(taskId);
        if (exist == null || !exist.getUserId().equals(userId)) {
            throw new RuntimeException("任务不存在");
        }
        exist.setTotalSeconds(exist.getTotalSeconds() + seconds);
        taskMapper.updateById(exist);

        StudySession session = new StudySession();
        session.setTaskId(taskId);
        session.setUserId(userId);
        session.setDurationSeconds(seconds);
        session.setEndedAt(LocalDateTime.now());
        session.setStartedAt(LocalDateTime.now().minusSeconds(seconds));
        session.setRecordDate(exist.getRecordDate());
        studySessionMapper.insert(session);

        return exist;
    }

    @Override
    public List<TaskComment> getComments(Long userId, Long taskId) {
        return taskCommentMapper.selectByTaskId(taskId);
    }

    @Override
    public TaskComment addComment(Long userId, TaskComment comment) {
        comment.setUserId(userId);
        taskCommentMapper.insert(comment);
        return comment;
    }

    @Override
    public void deleteComment(Long userId, Long commentId) {
        taskCommentMapper.deleteById(commentId);
    }

    @Override
    public TaskStatsVO getStatsByDate(Long userId, LocalDate date) {
        int pomodoroCount = studySessionMapper.countByUserIdAndDate(userId, date);
        int completedTaskCount = taskMapper.countCompletedTasks(userId, date);
        int totalTaskCount = taskMapper.countTotalTasks(userId, date);

        List<Task> tasks = taskMapper.selectByUserIdAndDate(userId, date);
        int totalFocusSeconds = tasks.stream()
                .mapToInt(Task::getTotalSeconds)
                .sum();

        return TaskStatsVO.builder()
                .pomodoroCount(pomodoroCount)
                .totalFocusSeconds(totalFocusSeconds)
                .completedTaskCount(completedTaskCount)
                .totalTaskCount(totalTaskCount)
                .build();
    }
}
