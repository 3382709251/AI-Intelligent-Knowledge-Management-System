package com.knowledgebase.modules.note.dto;

import lombok.Data;

@Data
public class NoteQueryRequest {
    private String keyword;
    private Long categoryId;
    private Long tagId;
    private Integer page = 1;
    private Integer size = 20;
}
