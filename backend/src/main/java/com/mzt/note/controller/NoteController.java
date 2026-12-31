package com.mzt.note.controller;

import com.mzt.note.common.PageResult;
import com.mzt.note.common.Result;
import com.mzt.note.dto.NoteDTO;
import com.mzt.note.entity.Note;
import com.mzt.note.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @GetMapping
    public Result<PageResult<Note>> page(@RequestParam(required = false) Integer categoryId,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(noteService.page(categoryId, keyword, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Note> detail(@PathVariable Integer id) {
        return Result.success(noteService.getById(id));
    }

    @PostMapping
    public Result<Note> create(@Valid @RequestBody NoteDTO dto) {
        return Result.success(noteService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<Note> update(@PathVariable Integer id, @Valid @RequestBody NoteDTO dto) {
        return Result.success(noteService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        noteService.delete(id);
        return Result.success();
    }
}
