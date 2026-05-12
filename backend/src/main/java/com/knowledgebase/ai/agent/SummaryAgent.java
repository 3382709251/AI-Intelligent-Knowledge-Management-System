package com.knowledgebase.ai.agent;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.knowledgebase.ai.client.DeepSeekClient;
import com.knowledgebase.ai.client.DeepSeekProperties;
import com.knowledgebase.ai.entity.AiSummary;
import com.knowledgebase.ai.mapper.AiSummaryMapper;
import com.knowledgebase.ai.model.ChatRequest;
import com.knowledgebase.ai.model.SummaryResult;
import com.knowledgebase.ai.prompt.PromptTemplates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SummaryAgent {

    private final DeepSeekClient deepSeekClient;
    private final DeepSeekProperties properties;
    private final AiSummaryMapper aiSummaryMapper;

    public SummaryResult summarize(String title, String content) {
        String systemPrompt = PromptTemplates.summarySystem();
        String userPrompt = PromptTemplates.summaryUser(title + "\n\n" + content);

        ChatRequest request = ChatRequest.of(
                properties.getModel(), systemPrompt, userPrompt,
                properties.getMaxTokens(), properties.getTemperatureSummarize(), true);

        SummaryResult result = deepSeekClient.chatCompletionWithRetry(request, SummaryResult.class);
        return result;
    }

    public void saveSummary(Long noteId, SummaryResult result) {
        // Delete old summary if exists
        aiSummaryMapper.delete(new LambdaQueryWrapper<AiSummary>().eq(AiSummary::getNoteId, noteId));

        AiSummary summary = new AiSummary();
        summary.setNoteId(noteId);
        summary.setOneLine(result.getOneLine());
        summary.setShortSummary(result.getShortSummary());
        summary.setDetailedSummary(result.getDetailedSummary());
        aiSummaryMapper.insert(summary);
    }

    public AiSummary getSummary(Long noteId) {
        return aiSummaryMapper.selectOne(
                new LambdaQueryWrapper<AiSummary>().eq(AiSummary::getNoteId, noteId));
    }
}
