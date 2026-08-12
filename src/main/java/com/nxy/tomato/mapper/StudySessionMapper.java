package com.nxy.tomato.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nxy.tomato.entity.StudySession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StudySessionMapper extends BaseMapper<StudySession> {

    /**
     * 查询某用户某天的所有学习记录
     */
    @Select("SELECT * FROM study_session WHERE user_id = #{userId} AND record_date = #{recordDate} ORDER BY started_at DESC")
    List<StudySession> selectByUserIdAndDate(@Param("userId") Long userId, @Param("recordDate") LocalDate recordDate);

    /**
     * 统计某用户某天的番茄数（study_session 记录数）
     */
    @Select("SELECT COUNT(*) FROM study_session WHERE user_id = #{userId} AND record_date = #{recordDate}")
    int countByUserIdAndDate(@Param("userId") Long userId, @Param("recordDate") LocalDate recordDate);
}
