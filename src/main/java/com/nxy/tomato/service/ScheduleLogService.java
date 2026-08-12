package com.nxy.tomato.service;

import com.nxy.tomato.entity.ScheduleLog;

import java.util.List;

public interface ScheduleLogService {

    /**
     * 开始任务
     */
    ScheduleLog startJob(String jobName, String jobType);

    /**
     * 任务成功
     */
    void success(Long logId, int resultCount);

    /**
     * 任务失败
     */
    void fail(Long logId, String errorMsg);

    /**
     * 查询最近日志
     */
    List<ScheduleLog> getRecentLogs(int limit);
}
