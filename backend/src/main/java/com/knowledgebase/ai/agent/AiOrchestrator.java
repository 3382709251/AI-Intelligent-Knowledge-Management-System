package com.knowledgebase.ai.agent;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.knowledgebase.ai.model.ClassificationResult;
import com.knowledgebase.ai.model.SummaryResult;
import com.knowledgebase.ai.model.TagResult;
import com.knowledgebase.modules.category.entity.Category;
import com.knowledgebase.modules.category.mapper.CategoryMapper;
import com.knowledgebase.modules.note.entity.Note;
import com.knowledgebase.modules.note.mapper.NoteMapper;
import com.knowledgebase.modules.tag.entity.NoteTag;
import com.knowledgebase.modules.tag.entity.Tag;
import com.knowledgebase.modules.tag.mapper.NoteTagMapper;
import com.knowledgebase.modules.tag.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiOrchestrator {

    private final NoteMapper noteMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final NoteTagMapper noteTagMapper;
    private final ClassificationAgent classificationAgent;
    private final TaggingAgent taggingAgent;
    private final SummaryAgent summaryAgent;
    private final RelationAgent relationAgent;

    @Async
    public void analyzeNoteAsync(Long userId, Long noteId) {
        try {
            Note note = noteMapper.selectById(noteId);
            if (note == null) return;

            String title = note.getTitle();
            String content = note.getContent();

            // 1. Classify (save category)
            try {
                ClassificationResult clsResult = classificationAgent.classify(userId, title, content);
                Long categoryId = findOrCreateCategory(userId, clsResult);
                if (categoryId != null) {
                    note.setCategoryId(categoryId);
                    noteMapper.updateById(note);
                }
            } catch (Exception e) {
                log.error("Auto classify failed for note {}", noteId, e);
            }

            // 2. Tag (save tags)
            try {
                TagResult tagResult = taggingAgent.generateTags(title, content);
                for (String tagName : tagResult.getTags()) {
                    Long tagId = findOrCreateTag(userId, tagName);
                    NoteTag nt = new NoteTag();
                    nt.setNoteId(noteId);
                    nt.setTagId(tagId);
                    try {
                        noteTagMapper.insert(nt);
                    } catch (Exception ignored) {
                        // Ignore duplicate key
                    }
                }
            } catch (Exception e) {
                log.error("Auto tag failed for note {}", noteId, e);
            }

            // 3. Summarize (save summaries)
            try {
                SummaryResult summaryResult = summaryAgent.summarize(title, content);
                summaryAgent.saveSummary(noteId, summaryResult);
            } catch (Exception e) {
                log.error("Auto summarize failed for note {}", noteId, e);
            }

            // 4. Relations
            try {
                var relations = relationAgent.detectRelations(userId, noteId, title, content);
                relationAgent.saveRelations(noteId, relations);
            } catch (Exception e) {
                log.error("Auto relation detection failed for note {}", noteId, e);
            }

            log.info("Async AI analysis completed for note {}", noteId);
        } catch (Exception e) {
            log.error("Async AI analysis failed for note {}", noteId, e);
        }
    }

    private Long findOrCreateCategory(Long userId, ClassificationResult result) {
        // Try to find existing child category
        Category parent = categoryMapper.selectOne(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getUserId, userId)
                        .eq(Category::getParentId, 0)
                        .eq(Category::getCategoryName, result.getLevel1()));

        if (parent == null) {
            parent = new Category();
            parent.setUserId(userId);
            parent.setCategoryName(result.getLevel1());
            parent.setParentId(0L);
            categoryMapper.insert(parent);
        }

        Category child = categoryMapper.selectOne(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getUserId, userId)
                        .eq(Category::getParentId, parent.getId())
                        .eq(Category::getCategoryName, result.getLevel2()));

        if (child == null) {
            child = new Category();
            child.setUserId(userId);
            child.setCategoryName(result.getLevel2());
            child.setParentId(parent.getId());
            categoryMapper.insert(child);
        }

        return child.getId();
    }

    private Long findOrCreateTag(Long userId, String tagName) {
        Tag tag = tagMapper.selectOne(
                new LambdaQueryWrapper<Tag>()
                        .eq(Tag::getUserId, userId)
                        .eq(Tag::getTagName, tagName));
        if (tag == null) {
            tag = new Tag();
            tag.setUserId(userId);
            tag.setTagName(tagName);
            tagMapper.insert(tag);
        }
        return tag.getId();
    }
}
