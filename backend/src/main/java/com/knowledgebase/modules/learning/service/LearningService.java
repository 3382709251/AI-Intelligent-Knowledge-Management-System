package com.knowledgebase.modules.learning.service;

import com.knowledgebase.modules.learning.vo.LearningStatsVO;

public interface LearningService {
    LearningStatsVO getStats(Long userId);
}
