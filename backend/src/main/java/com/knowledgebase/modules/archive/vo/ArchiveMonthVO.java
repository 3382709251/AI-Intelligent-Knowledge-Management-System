package com.knowledgebase.modules.archive.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ArchiveMonthVO {
    private int year;
    private int month;
    private int count;
    private List<ArchiveNoteVO> notes;

    @Data
    @Builder
    public static class ArchiveNoteVO {
        private Long id;
        private String title;
        private String categoryName;
        private LocalDateTime createTime;
    }
}
