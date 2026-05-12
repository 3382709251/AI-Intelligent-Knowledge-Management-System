package com.knowledgebase.modules.learning.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class LearningStatsVO {
    private long totalNotes;
    private int currentStreak;
    private int longestStreak;
    private long thisWeekNotes;
    private List<WeeklyCount> weeklyTrend;
    private List<CategoryDist> categoryDistribution;

    @Data
    @Builder
    public static class WeeklyCount {
        private String week;
        private long count;
    }

    @Data
    @Builder
    public static class CategoryDist {
        private String name;
        private long count;
    }
}
