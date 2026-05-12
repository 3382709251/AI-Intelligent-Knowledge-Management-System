package com.knowledgebase.ai.agent;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.knowledgebase.ai.client.DeepSeekClient;
import com.knowledgebase.ai.client.DeepSeekProperties;
import com.knowledgebase.ai.model.ChatRequest;
import com.knowledgebase.ai.model.ClassificationResult;
import com.knowledgebase.ai.prompt.PromptTemplates;
import com.knowledgebase.modules.category.entity.Category;
import com.knowledgebase.modules.category.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClassificationAgent {

    private final DeepSeekClient deepSeekClient;
    private final DeepSeekProperties properties;
    private final CategoryMapper categoryMapper;

    public ClassificationResult classify(Long userId, String title, String content) {
        List<String> existingCategories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().eq(Category::getUserId, userId))
                .stream()
                .map(c -> {
                    if (c.getParentId() != null && c.getParentId() > 0) {
                        Category parent = categoryMapper.selectById(c.getParentId());
                        if (parent != null) {
                            return parent.getCategoryName() + "/" + c.getCategoryName();
                        }
                    }
                    return c.getCategoryName();
                })
                .distinct()
                .collect(Collectors.toList());

        String systemPrompt = PromptTemplates.classificationSystem(existingCategories);
        String userPrompt = PromptTemplates.classificationUser(title + "\n" + content);

        ChatRequest request = ChatRequest.of(
                properties.getModel(), systemPrompt, userPrompt,
                properties.getMaxTokens(), properties.getTemperatureClassify(), true);

        return deepSeekClient.chatCompletionWithRetry(request, ClassificationResult.class);
    }
}
