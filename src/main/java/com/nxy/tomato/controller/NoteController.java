// NoteController.java
package com.nxy.tomato.controller;

import com.nxy.tomato.common.Result;
import com.nxy.tomato.entity.Note;
import com.nxy.tomato.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @GetMapping
    public Result<List<Note>> list(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(noteService.list(date, keyword, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Note> detail(@PathVariable Long id) {
        Note note = noteService.getById(id);
        if (note == null) return Result.error("笔记不存在");
        return Result.success(note);
    }

    @PostMapping
    public Result<Note> create(@RequestBody Note note) {
        return Result.success(noteService.create(note));
    }

    @PutMapping("/{id}")
    public Result<Note> update(@PathVariable Long id, @RequestBody Note note) {
        return Result.success(noteService.update(id, note));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noteService.delete(id);
        return Result.success(null);
    }
}
