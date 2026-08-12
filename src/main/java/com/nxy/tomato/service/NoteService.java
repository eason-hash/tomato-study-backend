// NoteService.java
package com.nxy.tomato.service;

import com.nxy.tomato.entity.Note;
import java.util.Date;
import java.util.List;

public interface NoteService {
    Note getById(Long id);
    List<Note> list(String date, String keyword, int page, int pageSize);
    Note create(Note note);
    Note update(Long id, Note note);
    void delete(Long id);
}
