package com.knowledgebase.ai.agent;

import com.knowledgebase.ai.client.DeepSeekClient;
import com.knowledgebase.ai.client.DeepSeekProperties;
import com.knowledgebase.ai.model.ChatRequest;
import com.knowledgebase.ai.model.TagResult;
import com.knowledgebase.ai.prompt.PromptTemplates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TaggingAgent {

    private final DeepSeekClient deepSeekClient;
    private final DeepSeekProperties properties;

    public TagResult generateTags(String title, String content) {
        String systemPrompt = PromptTemplates.taggingSystem();
        String userPrompt = PromptTemplates.taggingUser(title + "\n" + content);

        ChatRequest request = ChatRequest.of(
                properties.getModel(), systemPrompt, userPrompt,
                properties.getMaxTokens(), properties.getTemperatureTag(), true);

        return deepSeekClient.chatCompletionWithRetry(request, TagResult.class);
    }
}
