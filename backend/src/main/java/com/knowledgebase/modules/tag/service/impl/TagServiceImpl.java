package com.knowledgebase.modules.tag.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.knowledgebase.common.exception.BusinessException;
import com.knowledgebase.common.exception.ErrorCode;
import com.knowledgebase.modules.tag.entity.NoteTag;
import com.knowledgebase.modules.tag.entity.Tag;
import com.knowledgebase.modules.tag.mapper.NoteTagMapper;
import com.knowledgebase.modules.tag.mapper.TagMapper;
import com.knowledgebase.modules.tag.service.TagService;
import com.knowledgebase.modules.tag.vo.TagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    private final TagMapper tagMapper;
    private final NoteTagMapper noteTagMapper;

    @Override
    public List<TagVO> getUserTags(Long userId) {
        List<Tag> tags = list(new LambdaQueryWrapper<Tag>().eq(Tag::getUserId, userId));

        List<NoteTag> allLinks = noteTagMapper.selectList(null);
        Map<Long, Long> countMap = allLinks.stream()
                .collect(Collectors.groupingBy(NoteTag::getTagId, Collectors.counting()));

        return tags.stream()
                .map(t -> TagVO.builder()
                        .id(t.getId())
                        .name(t.getTagName())
                        .noteCount(countMap.getOrDefault(t.getId(), 0L).intValue())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public TagVO createTag(Long userId, String tagName) {
        Tag existing = getOne(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, userId)
                .eq(Tag::getTagName, tagName));
        if (existing != null) {
            throw new BusinessException(ErrorCode.TAG_NAME_EXISTS);
        }
        Tag tag = new Tag();
        tag.setUserId(userId);
        tag.setTagName(tagName);
        save(tag);
        return TagVO.builder().id(tag.getId()).name(tag.getTagName()).noteCount(0).build();
    }

    @Override
    @Transactional
    public void deleteTag(Long userId, Long tagId) {
        Tag tag = getById(tagId);
        if (tag == null || !tag.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.TAG_NOT_FOUND);
        }
        removeById(tagId);
        noteTagMapper.delete(new LambdaQueryWrapper<NoteTag>().eq(NoteTag::getTagId, tagId));
    }
}
