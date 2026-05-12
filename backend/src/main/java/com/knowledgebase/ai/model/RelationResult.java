package com.knowledgebase.ai.model;

import lombok.Data;

import java.util.List;

@Data
public class RelationResult {
    private List<Relation> relations;

    @Data
    public static class Relation {
        private String type;
        private String title;
        private String description;
    }
}
