package com.knowledgebase.modules.note.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.knowledgebase.ai.agent.AiOrchestrator;
import com.knowledgebase.common.exception.BusinessException;
import com.knowledgebase.common.exception.ErrorCode;
import com.knowledgebase.modules.category.entity.Category;
import com.knowledgebase.modules.category.mapper.CategoryMapper;
import com.knowledgebase.modules.note.dto.NoteCreateRequest;
import com.knowledgebase.modules.note.dto.NoteQueryRequest;
import com.knowledgebase.modules.note.dto.NoteUpdateRequest;
import com.knowledgebase.modules.note.entity.Note;
import com.knowledgebase.modules.note.mapper.NoteMapper;
import com.knowledgebase.modules.note.service.NoteService;
import com.knowledgebase.modules.note.vo.NoteListVO;
import com.knowledgebase.modules.note.vo.NoteVO;
import com.knowledgebase.modules.tag.entity.NoteTag;
import com.knowledgebase.modules.tag.entity.Tag;
import com.knowledgebase.modules.tag.mapper.NoteTagMapper;
import com.knowledgebase.modules.tag.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl extends ServiceImpl<NoteMapper, Note> implements NoteService {

    private final NoteMapper noteMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final NoteTagMapper noteTagMapper;
    private final AiOrchestrator aiOrchestrator;

    @Override
    @Transactional
    public NoteVO createNote(Long userId, NoteCreateRequest request) {
        Note note = new Note();
        note.setUserId(userId);
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setCategoryId(request.getCategoryId());
        note.setVersion(1);
        save(note);

        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            for (Long tagId : request.getTagIds()) {
                NoteTag nt = new NoteTag();
                nt.setNoteId(note.getId());
                nt.setTagId(tagId);
                noteTagMapper.insert(nt);
            }
        }

        aiOrchestrator.analyzeNoteAsync(userId, note.getId());
        return buildNoteVO(note);
    }

    @Override
    @Transactional
    public NoteVO updateNote(Long userId, Long noteId, NoteUpdateRequest request) {
        Note note = getOwnNote(userId, noteId);

        if (StringUtils.hasText(request.getTitle())) {
            note.setTitle(request.getTitle());
        }
        if (StringUtils.hasText(request.getContent())) {
            note.setContent(request.getContent());
            note.setVersion(note.getVersion() + 1);
        }
        if (request.getCategoryId() != null) {
            note.setCategoryId(request.getCategoryId());
        }
        updateById(note);

        if (request.getTagIds() != null) {
            noteTagMapper.delete(new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getNoteId, noteId));
            for (Long tagId : request.getTagIds()) {
                NoteTag nt = new NoteTag();
                nt.setNoteId(noteId);
                nt.setTagId(tagId);
                noteTagMapper.insert(nt);
            }
        }

        return buildNoteVO(note);
    }

    @Override
    @Transactional
    public void deleteNote(Long userId, Long noteId) {
        Note note = getOwnNote(userId, noteId);
        removeById(note.getId());
        noteTagMapper.delete(new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getNoteId, noteId));
    }

    @Override
    public NoteVO getNoteById(Long userId, Long noteId) {
        Note note = getOwnNote(userId, noteId);
        return buildNoteVO(note);
    }

    @Override
    public IPage<NoteListVO> listNotes(Long userId, NoteQueryRequest request) {
        Page<Note> page = new Page<>(request.getPage(), request.getSize());

        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, userId)
                .orderByDesc(Note::getUpdateTime);

        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w.like(Note::getTitle, request.getKeyword())
                    .or()
                    .like(Note::getContent, request.getKeyword()));
        }
        if (request.getCategoryId() != null) {
            wrapper.eq(Note::getCategoryId, request.getCategoryId());
        }

        IPage<Note> notePage = page(page, wrapper);

        // Load tags for each note
        Map<Long, List<NoteVO.TagBriefVO>> tagMap = loadTagMap(
                notePage.getRecords().stream().map(Note::getId).collect(Collectors.toList()));

        Map<Long, String> categoryMap = loadCategoryMap(
                notePage.getRecords().stream().map(Note::getCategoryId)
                        .filter(id -> id != null)
                        .distinct()
                        .collect(Collectors.toList()));

        return notePage.convert(note -> {
            String excerpt = note.getContent();
            if (excerpt != null && excerpt.length() > 200) {
                excerpt = excerpt.substring(0, 200) + "...";
            }
            return NoteListVO.builder()
                    .id(note.getId())
                    .title(note.getTitle())
                    .excerpt(excerpt)
                    .categoryId(note.getCategoryId())
                    .categoryName(categoryMap.get(note.getCategoryId()))
                    .tags(tagMap.getOrDefault(note.getId(), Collections.emptyList()))
                    .createTime(note.getCreateTime())
                    .updateTime(note.getUpdateTime())
                    .build();
        });
    }

    private Note getOwnNote(Long userId, Long noteId) {
        Note note = getById(noteId);
        if (note == null) {
            throw new BusinessException(ErrorCode.NOTE_NOT_FOUND);
        }
        if (!note.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOTE_ACCESS_DENIED);
        }
        return note;
    }

    private NoteVO buildNoteVO(Note note) {
        List<NoteVO.TagBriefVO> tags = loadTags(note.getId());
        String categoryName = null;
        if (note.getCategoryId() != null) {
            Category category = categoryMapper.selectById(note.getCategoryId());
            if (category != null) {
                categoryName = category.getCategoryName();
            }
        }
        return NoteVO.builder()
                .id(note.getId())
                .title(note.getTitle())
                .content(note.getContent())
                .categoryId(note.getCategoryId())
                .categoryName(categoryName)
                .tags(tags)
                .version(note.getVersion())
                .createTime(note.getCreateTime())
                .updateTime(note.getUpdateTime())
                .build();
    }

    private List<NoteVO.TagBriefVO> loadTags(Long noteId) {
        List<NoteTag> noteTags = noteTagMapper.selectList(
                new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getNoteId, noteId));
        if (noteTags.isEmpty()) return Collections.emptyList();

        List<Long> tagIds = noteTags.stream().map(NoteTag::getTagId).collect(Collectors.toList());
        List<Tag> tags = tagMapper.selectBatchIds(tagIds);
        return tags.stream()
                .map(t -> NoteVO.TagBriefVO.builder().id(t.getId()).name(t.getTagName()).build())
                .collect(Collectors.toList());
    }

    private Map<Long, List<NoteVO.TagBriefVO>> loadTagMap(List<Long> noteIds) {
        if (noteIds.isEmpty()) return Collections.emptyMap();
        List<NoteTag> noteTags = noteTagMapper.selectList(
                new LambdaQueryWrapper<NoteTag>().in(NoteTag::getNoteId, noteIds));
        if (noteTags.isEmpty()) return Collections.emptyMap();

        List<Long> tagIds = noteTags.stream().map(NoteTag::getTagId).distinct().collect(Collectors.toList());
        Map<Long, String> tagNameMap = tagMapper.selectBatchIds(tagIds).stream()
                .collect(Collectors.toMap(Tag::getId, Tag::getTagName));

        return noteTags.stream()
                .collect(Collectors.groupingBy(NoteTag::getNoteId,
                        Collectors.mapping(nt -> NoteVO.TagBriefVO.builder()
                                .id(nt.getTagId())
                                .name(tagNameMap.get(nt.getTagId()))
                                .build(), Collectors.toList())));
    }

    private Map<Long, String> loadCategoryMap(List<Long> categoryIds) {
        if (categoryIds.isEmpty()) return Collections.emptyMap();
        return categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getCategoryName));
    }
}
