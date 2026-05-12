package com.knowledgebase.ai.agent;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.knowledgebase.ai.client.DeepSeekClient;
import com.knowledgebase.ai.client.DeepSeekProperties;
import com.knowledgebase.ai.model.ChatRequest;
import com.knowledgebase.ai.model.ChatResponse;
import com.knowledgebase.ai.prompt.PromptTemplates;
import com.knowledgebase.modules.note.entity.Note;
import com.knowledgebase.modules.note.mapper.NoteMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QaAgent {

    private final DeepSeekClient deepSeekClient;
    private final DeepSeekProperties properties;
    private final NoteMapper noteMapper;
    private final ObjectMapper objectMapper;

    @Data
    public static class QaResponse {
        private String answer;
        private List<SourceNote> sources;
    }

    @Data
    public static class SourceNote {
        private Long id;
        private String title;
    }

    public QaResponse answer(Long userId, String question, List<ChatRequest.Message> history) {
        // Step 1: Retrieve relevant notes using FULLTEXT search
        List<Note> relevantNotes = searchRelevantNotes(userId, question);

        // Step 2: Build context from retrieved notes
        StringBuilder context = new StringBuilder();
        for (Note note : relevantNotes) {
            String excerpt = note.getContent();
            if (excerpt.length() > 500) excerpt = excerpt.substring(0, 500);
            context.append("【").append(note.getTitle()).append("】\n").append(excerpt).append("\n\n");
        }

        String systemPrompt = PromptTemplates.qaSystem(context.toString());

        // Step 3: Build messages with history
        List<ChatRequest.Message> messages = new ArrayList<>();
        messages.add(ChatRequest.Message.builder().role("system").content(systemPrompt).build());
        if (history != null) {
            messages.addAll(history);
        }
        messages.add(ChatRequest.Message.builder().role("user").content(question).build());

        ChatRequest request = ChatRequest.builder()
                .model(properties.getModel())
                .messages(messages)
                .maxTokens(properties.getMaxTokens())
                .temperature(properties.getTemperatureQa())
                .build();

        ChatResponse response = deepSeekClient.chatCompletionWithRetry(request);

        // Build source citations
        List<SourceNote> sources = relevantNotes.stream()
                .map(n -> {
                    SourceNote s = new SourceNote();
                    s.setId(n.getId());
                    s.setTitle(n.getTitle());
                    return s;
                })
                .collect(Collectors.toList());

        QaResponse qaResponse = new QaResponse();
        qaResponse.setAnswer(response.getContent());
        qaResponse.setSources(sources);
        return qaResponse;
    }

    private List<Note> searchRelevantNotes(Long userId, String question) {
        // First try FULLTEXT search
        try {
            String query = question.replaceAll("[^\\w\\u4e00-\\u9fff]", " ");
            List<Note> results = noteMapper.fulltextSearch(userId, query, 5);
            if (!results.isEmpty()) return results;
        } catch (Exception e) {
            log.debug("FULLTEXT search failed, falling back to LIKE: {}", e.getMessage());
        }

        // Fallback: LIKE search
        return noteMapper.searchNotes(userId, question, null, null);
    }
}
