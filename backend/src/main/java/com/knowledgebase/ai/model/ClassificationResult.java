package com.knowledgebase.ai.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ClassificationResult {
    @JsonProperty("level1")
    private String level1;

    @JsonProperty("level2")
    private String level2;

    private Double confidence;

    private String reasoning;
}
