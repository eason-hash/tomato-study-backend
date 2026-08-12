// NoteServiceImpl.java
package com.nxy.tomato.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nxy.tomato.entity.Note;
import com.nxy.tomato.mapper.NoteMapper;
import com.nxy.tomato.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteMapper noteMapper;

    @Override
    public Note getById(Long id) {
        return noteMapper.selectById(id);
    }

    private static final int MAX_PAGE_SIZE = 100;

    @Override
    public List<Note> list(String date, String keyword, int page, int pageSize) {
        int safePageSize = Math.min(pageSize, MAX_PAGE_SIZE);
        if (StringUtils.hasText(keyword)) {
            return noteMapper.searchByKeyword(keyword);
        }
        if (StringUtils.hasText(date)) {
            return noteMapper.selectByDate(LocalDate.parse(date));
        }
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Note::getDate).orderByDesc(Note::getUpdatedAt);
        wrapper.last("LIMIT " + page * safePageSize + ", " + safePageSize);
        return noteMapper.selectList(wrapper);
    }

    @Override
    public Note create(Note note) {
        note.setId(null);  // Force auto-generate
        if (note.getDate() == null) note.setDate(LocalDate.now());
        if (StringUtils.isEmpty(note.getStatus())) note.setStatus("draft");
        noteMapper.insert(note);
        return note;
    }

    @Override
    public Note update(Long id, Note note) {
        Note exist = noteMapper.selectById(id);
        if (exist == null) throw new RuntimeException("笔记不存在");

        exist.setTitle(note.getTitle());
        exist.setContent(note.getContent());
        exist.setDate(note.getDate());
        exist.setTags(note.getTags());
        exist.setStatus(note.getStatus());

        noteMapper.updateById(exist);
        return exist;
    }

    @Override
    public void delete(Long id) {
        noteMapper.deleteById(id);
    }
}
