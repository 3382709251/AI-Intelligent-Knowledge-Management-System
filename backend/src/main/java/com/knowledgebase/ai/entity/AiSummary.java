package com.knowledgebase.ai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_summary")
public class AiSummary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long noteId;

    private String oneLine;

    private String shortSummary;

    private String detailedSummary;

    private LocalDateTime createTime;
}
