package com.knowledgebase.modules.note.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class NoteListVO {
    private Long id;
    private String title;
    private String excerpt;
    private Long categoryId;
    private String categoryName;
    private List<NoteVO.TagBriefVO> tags;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
