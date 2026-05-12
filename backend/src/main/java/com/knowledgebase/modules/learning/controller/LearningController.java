package com.knowledgebase.modules.learning.controller;

import com.knowledgebase.common.response.Result;
import com.knowledgebase.common.util.SecurityUtils;
import com.knowledgebase.modules.learning.service.LearningService;
import com.knowledgebase.modules.learning.vo.LearningStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/learning")
@RequiredArgsConstructor
public class LearningController {

    private final LearningService learningService;

    @GetMapping("/stats")
    public Result<LearningStatsVO> stats() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(learningService.getStats(userId));
    }
}
