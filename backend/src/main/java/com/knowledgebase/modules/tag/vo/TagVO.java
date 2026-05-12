package com.knowledgebase.modules.tag.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TagVO {
    private Long id;
    private String name;
    private int noteCount;
}
