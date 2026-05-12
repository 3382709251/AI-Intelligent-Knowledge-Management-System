package com.knowledgebase.ai.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SummaryResult {

    @JsonProperty("one_line")
    private String oneLine;

    @JsonProperty("short_summary")
    private String shortSummary;

    @JsonProperty("detailed_summary")
    private String detailedSummary;
}
