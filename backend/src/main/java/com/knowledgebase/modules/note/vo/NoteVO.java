package com.knowledgebase.modules.note.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class NoteVO {
    private Long id;
    private String title;
    private String content;
    private Long categoryId;
    private String categoryName;
    private List<TagBriefVO> tags;
    private String aiSummary;
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @Data
    @Builder
    public static class TagBriefVO {
        private Long id;
        private String name;
    }
}
