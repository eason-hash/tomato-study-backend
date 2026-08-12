package com.nxy.tomato.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TaskStatsVO {
    /** 今日番茄数（study_session 记录数） */
    private int pomodoroCount;

    /** 今日专注总秒数（task.total_seconds 求和） */
    private int totalFocusSeconds;

    /** 今日已完成任务数 */
    private int completedTaskCount;

    /** 今日总任务数 */
    private int totalTaskCount;
}
