package com.knowledgebase.ai.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class QaResult {
    private String answer;

    @JsonProperty("cited_notes")
    private List<Long> citedNotes;
}
