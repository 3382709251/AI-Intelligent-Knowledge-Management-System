package com.knowledgebase.modules.note.dto;

import lombok.Data;

import java.util.List;

@Data
public class NoteUpdateRequest {
    private String title;
    private String content;
    private Long categoryId;
    private List<Long> tagIds;
}
