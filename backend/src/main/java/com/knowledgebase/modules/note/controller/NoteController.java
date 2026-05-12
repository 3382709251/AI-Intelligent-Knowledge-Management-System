package com.knowledgebase.modules.note.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.knowledgebase.common.response.PageResult;
import com.knowledgebase.common.response.Result;
import com.knowledgebase.common.util.SecurityUtils;
import com.knowledgebase.modules.note.dto.NoteCreateRequest;
import com.knowledgebase.modules.note.dto.NoteQueryRequest;
import com.knowledgebase.modules.note.dto.NoteUpdateRequest;
import com.knowledgebase.modules.note.service.NoteService;
import com.knowledgebase.modules.note.vo.NoteListVO;
import com.knowledgebase.modules.note.vo.NoteVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @GetMapping
    public Result<PageResult<NoteListVO>> list(NoteQueryRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        IPage<NoteListVO> page = noteService.listNotes(userId, request);
        return Result.success(PageResult.success(
                page.getRecords(), page.getTotal(), (int) page.getCurrent(), (int) page.getSize()));
    }

    @PostMapping
    public Result<NoteVO> create(@Valid @RequestBody NoteCreateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(noteService.createNote(userId, request));
    }

    @GetMapping("/{id}")
    public Result<NoteVO> getById(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(noteService.getNoteById(userId, id));
    }

    @PutMapping("/{id}")
    public Result<NoteVO> update(@PathVariable Long id, @RequestBody NoteUpdateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(noteService.updateNote(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        noteService.deleteNote(userId, id);
        return Result.success();
    }
}
