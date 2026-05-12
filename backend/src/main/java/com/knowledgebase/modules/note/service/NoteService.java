package com.knowledgebase.modules.note.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.knowledgebase.modules.note.dto.NoteCreateRequest;
import com.knowledgebase.modules.note.dto.NoteQueryRequest;
import com.knowledgebase.modules.note.dto.NoteUpdateRequest;
import com.knowledgebase.modules.note.entity.Note;
import com.knowledgebase.modules.note.vo.NoteListVO;
import com.knowledgebase.modules.note.vo.NoteVO;

public interface NoteService extends IService<Note> {

    NoteVO createNote(Long userId, NoteCreateRequest request);

    NoteVO updateNote(Long userId, Long noteId, NoteUpdateRequest request);

    void deleteNote(Long userId, Long noteId);

    NoteVO getNoteById(Long userId, Long noteId);

    IPage<NoteListVO> listNotes(Long userId, NoteQueryRequest request);
}
