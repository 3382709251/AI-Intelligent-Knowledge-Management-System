package com.knowledgebase.modules.tag.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.knowledgebase.modules.tag.entity.Tag;
import com.knowledgebase.modules.tag.vo.TagVO;

import java.util.List;

public interface TagService extends IService<Tag> {

    List<TagVO> getUserTags(Long userId);

    TagVO createTag(Long userId, String tagName);

    void deleteTag(Long userId, Long tagId);
}
