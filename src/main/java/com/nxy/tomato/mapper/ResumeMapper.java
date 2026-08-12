package com.nxy.tomato.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nxy.tomato.entity.Resume;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ResumeMapper extends BaseMapper<Resume> {
    @Select("SELECT * FROM resume WHERE user_id = #{userId} ORDER BY uploaded_at DESC LIMIT 1")
    Resume selectLatestByUserId(@Param("userId") Long userId);
}
