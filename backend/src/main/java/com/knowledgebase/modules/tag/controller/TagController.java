package com.knowledgebase.modules.tag.controller;

import com.knowledgebase.common.response.Result;
import com.knowledgebase.common.util.SecurityUtils;
import com.knowledgebase.modules.tag.service.TagService;
import com.knowledgebase.modules.tag.vo.TagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public Result<List<TagVO>> list() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(tagService.getUserTags(userId));
    }

    @PostMapping
    public Result<TagVO> create(@RequestBody Map<String, String> body) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(tagService.createTag(userId, body.get("name")));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        tagService.deleteTag(userId, id);
        return Result.success();
    }
}
