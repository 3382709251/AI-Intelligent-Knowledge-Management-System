package com.knowledgebase.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("knowledge_relation")
public class KnowledgeRelationEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long sourceNoteId;

    private Long targetNoteId;

    private String relationType;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
