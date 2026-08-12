package com.nxy.tomato.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nxy.tomato.entity.Task;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface TaskMapper extends BaseMapper<Task> {

    /**
     * 查询某用户某天的所有任务
     */
    @Select("SELECT * FROM task WHERE user_id = #{userId} AND record_date = #{recordDate} ORDER BY created_at ASC")
    List<Task> selectByUserIdAndDate(@Param("userId") Long userId, @Param("recordDate") LocalDate recordDate);

    /**
     * 统计某天完成的任务数
     */
    @Select("SELECT COUNT(*) FROM task WHERE user_id = #{userId} AND record_date = #{recordDate} AND completed = 1")
    int countCompletedTasks(@Param("userId") Long userId, @Param("recordDate") LocalDate recordDate);

    /**
     * 统计某天总任务数
     */
    @Select("SELECT COUNT(*) FROM task WHERE user_id = #{userId} AND record_date = #{recordDate}")
    int countTotalTasks(@Param("userId") Long userId, @Param("recordDate") LocalDate recordDate);
}
