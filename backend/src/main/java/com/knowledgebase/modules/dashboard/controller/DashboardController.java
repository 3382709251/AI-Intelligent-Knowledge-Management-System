package com.knowledgebase.modules.dashboard.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.knowledgebase.ai.mapper.KnowledgeRelationMapper;
import com.knowledgebase.common.response.Result;
import com.knowledgebase.common.util.SecurityUtils;
import com.knowledgebase.modules.category.entity.Category;
import com.knowledgebase.modules.category.mapper.CategoryMapper;
import com.knowledgebase.modules.note.entity.Note;
import com.knowledgebase.modules.note.mapper.NoteMapper;
import com.knowledgebase.modules.tag.entity.Tag;
import com.knowledgebase.modules.tag.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final NoteMapper noteMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final KnowledgeRelationMapper relationMapper;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Long userId = SecurityUtils.getCurrentUserId();

        long noteCount = noteMapper.selectCount(
                new LambdaQueryWrapper<Note>().eq(Note::getUserId, userId));
        long categoryCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getUserId, userId));
        long tagCount = tagMapper.selectCount(
                new LambdaQueryWrapper<Tag>().eq(Tag::getUserId, userId));
        long relationCount = relationMapper.countByUserId(userId);

        List<Note> recentNotes = noteMapper.selectList(
                new LambdaQueryWrapper<Note>()
                        .eq(Note::getUserId, userId)
                        .orderByDesc(Note::getUpdateTime)
                        .last("LIMIT 5"));

        List<Map<String, Object>> recentList = recentNotes.stream().map(n -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", n.getId());
            m.put("title", n.getTitle());
            m.put("updateTime", n.getUpdateTime());
            if (n.getCategoryId() != null) {
                Category cat = categoryMapper.selectById(n.getCategoryId());
                m.put("categoryName", cat != null ? cat.getCategoryName() : null);
            }
            return m;
        }).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("noteCount", noteCount);
        result.put("categoryCount", categoryCount);
        result.put("tagCount", tagCount);
        result.put("relationCount", relationCount);
        result.put("recentNotes", recentList);
        return Result.success(result);
    }
}
