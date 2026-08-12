package com.nxy.tomato.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nxy.tomato.entity.TaskComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface TaskCommentMapper extends BaseMapper<TaskComment> {

    /**
     * 查询某任务的所有评论
     */
    @Select("SELECT * FROM task_comment WHERE task_id = #{taskId} ORDER BY created_at DESC")
    List<TaskComment> selectByTaskId(@Param("taskId") Long taskId);
}
