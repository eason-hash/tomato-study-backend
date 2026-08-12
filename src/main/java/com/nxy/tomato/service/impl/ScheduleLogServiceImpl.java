package com.nxy.tomato.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nxy.tomato.entity.ScheduleLog;
import com.nxy.tomato.mapper.ScheduleLogMapper;
import com.nxy.tomato.service.ScheduleLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleLogServiceImpl implements ScheduleLogService {

    private final ScheduleLogMapper scheduleLogMapper;

    @Override
    public ScheduleLog startJob(String jobName, String jobType) {
        ScheduleLog record = new ScheduleLog();
        record.setJobName(jobName);
        record.setJobType(jobType);
        record.setStatus(0);
        record.setStartTime(LocalDateTime.now());
        scheduleLogMapper.insert(record);
        log.info("任务开始: {} ({})", jobName, jobType);
        return record;
    }

    @Override
    public void success(Long logId, int resultCount) {
        ScheduleLog record = scheduleLogMapper.selectById(logId);
        if (record != null) {
            record.setStatus(1);
            record.setEndTime(LocalDateTime.now());
            record.setResultCount(resultCount);
            scheduleLogMapper.updateById(record);
            log.info("任务成功: {} (处理 {} 条)", record.getJobName(), resultCount);
        }
    }

    @Override
    public void fail(Long logId, String errorMsg) {
        ScheduleLog record = scheduleLogMapper.selectById(logId);
        if (record != null) {
            record.setStatus(2);
            record.setEndTime(LocalDateTime.now());
            record.setErrorMsg(errorMsg);
            scheduleLogMapper.updateById(record);
            log.error("任务失败: {} - {}", record.getJobName(), errorMsg);
        }
    }

    @Override
    public List<ScheduleLog> getRecentLogs(int limit) {
        return scheduleLogMapper.selectList(
                new LambdaQueryWrapper<ScheduleLog>()
                        .orderByDesc(ScheduleLog::getStartTime)
                        .last("LIMIT " + limit)
        );
    }
}
