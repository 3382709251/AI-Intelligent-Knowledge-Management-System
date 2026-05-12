package com.knowledgebase.modules.learning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.knowledgebase.modules.category.entity.Category;
import com.knowledgebase.modules.category.mapper.CategoryMapper;
import com.knowledgebase.modules.learning.service.LearningService;
import com.knowledgebase.modules.learning.vo.LearningStatsVO;
import com.knowledgebase.modules.note.entity.Note;
import com.knowledgebase.modules.note.mapper.NoteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LearningServiceImpl implements LearningService {

    private final NoteMapper noteMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public LearningStatsVO getStats(Long userId) {
        long totalNotes = noteMapper.selectCount(
                new LambdaQueryWrapper<Note>().eq(Note::getUserId, userId));

        // Streak calculation
        List<String> activeDates = noteMapper.getActiveDates(userId);
        Set<LocalDate> dateSet = activeDates.stream()
                .map(LocalDate::parse)
                .collect(Collectors.toSet());

        LocalDate today = LocalDate.now();
        int currentStreak = 0;
        LocalDate d = today;
        while (dateSet.contains(d)) {
            currentStreak++;
            d = d.minusDays(1);
        }

        int longestStreak = 0;
        if (!dateSet.isEmpty()) {
            List<LocalDate> sorted = dateSet.stream().sorted().collect(Collectors.toList());
            int streak = 1;
            for (int i = 1; i < sorted.size(); i++) {
                if (ChronoUnit.DAYS.between(sorted.get(i - 1), sorted.get(i)) == 1) {
                    streak++;
                } else {
                    longestStreak = Math.max(longestStreak, streak);
                    streak = 1;
                }
            }
            longestStreak = Math.max(longestStreak, streak);
        }

        // This week notes
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        long thisWeekNotes = noteMapper.selectCount(
                new LambdaQueryWrapper<Note>()
                        .eq(Note::getUserId, userId)
                        .ge(Note::getCreateTime, weekStart.atStartOfDay()));

        // Weekly trend (last 8 weeks)
        List<LearningStatsVO.WeeklyCount> weeklyTrend = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM/dd");
        for (int i = 7; i >= 0; i--) {
            LocalDate ws = today.minusWeeks(i).with(DayOfWeek.MONDAY);
            LocalDate we = ws.plusDays(6);
            long count = noteMapper.selectCount(
                    new LambdaQueryWrapper<Note>()
                            .eq(Note::getUserId, userId)
                            .ge(Note::getCreateTime, ws.atStartOfDay())
                            .le(Note::getCreateTime, we.plusDays(1).atStartOfDay()));
            weeklyTrend.add(LearningStatsVO.WeeklyCount.builder()
                    .week(ws.format(fmt))
                    .count(count)
                    .build());
        }

        // Category distribution
        List<Note> allNotes = noteMapper.selectList(
                new LambdaQueryWrapper<Note>()
                        .eq(Note::getUserId, userId)
                        .isNotNull(Note::getCategoryId));
        Map<Long, Long> catCounts = allNotes.stream()
                .collect(Collectors.groupingBy(Note::getCategoryId, Collectors.counting()));
        final Map<Long, String> catNames;
        if (!catCounts.isEmpty()) {
            catNames = categoryMapper.selectBatchIds(catCounts.keySet()).stream()
                    .collect(Collectors.toMap(Category::getId, Category::getCategoryName));
        } else {
            catNames = Collections.emptyMap();
        }
        List<LearningStatsVO.CategoryDist> catDist = catCounts.entrySet().stream()
                .map(e -> LearningStatsVO.CategoryDist.builder()
                        .name(catNames.getOrDefault(e.getKey(), "未分类"))
                        .count(e.getValue())
                        .build())
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .collect(Collectors.toList());

        return LearningStatsVO.builder()
                .totalNotes(totalNotes)
                .currentStreak(currentStreak)
                .longestStreak(longestStreak)
                .thisWeekNotes(thisWeekNotes)
                .weeklyTrend(weeklyTrend)
                .categoryDistribution(catDist)
                .build();
    }
}
