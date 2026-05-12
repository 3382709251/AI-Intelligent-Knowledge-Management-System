package com.knowledgebase.modules.note.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class NoteCreateRequest {

    @NotBlank(message = "笔记标题不能为空")
    private String title;

    @NotBlank(message = "笔记内容不能为空")
    private String content;

    private Long categoryId;

    private List<Long> tagIds;
}
