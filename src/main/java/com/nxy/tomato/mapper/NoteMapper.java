// NoteMapper.java
package com.nxy.tomato.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nxy.tomato.entity.Note;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface NoteMapper extends BaseMapper<Note> {
    @Select("SELECT * FROM note WHERE date = #{date} ORDER BY updated_at DESC")
    List<Note> selectByDate(@Param("date") LocalDate date);

    @Select("SELECT * FROM note WHERE title LIKE CONCAT('%', #{keyword}, '%') OR content LIKE CONCAT('%', #{keyword}, '%') ORDER BY date DESC, updated_at DESC")
    List<Note> searchByKeyword(@Param("keyword") String keyword);
}
