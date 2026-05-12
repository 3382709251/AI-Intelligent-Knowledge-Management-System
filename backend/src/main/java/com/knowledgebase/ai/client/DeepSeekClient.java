package com.knowledgebase.ai.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.knowledgebase.ai.model.ChatRequest;
import com.knowledgebase.ai.model.ChatResponse;
import com.knowledgebase.common.exception.BusinessException;
import com.knowledgebase.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeepSeekClient {

    private final DeepSeekProperties properties;
    private final ObjectMapper objectMapper;

    private RestClient restClient() {
        return RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + properties.getApiKey())
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public ChatResponse chatCompletion(ChatRequest request) {
        try {
            log.debug("DeepSeek request: model={}, messages={}", request.getModel(), request.getMessages().size());
            ChatResponse response = restClient()
                    .post()
                    .uri("/chat/completions")
                    .body(request)
                    .retrieve()
                    .body(ChatResponse.class);
            log.debug("DeepSeek response: tokens used, content length={}",
                    response.getContent() != null ? response.getContent().length() : 0);
            return response;
        } catch (Exception e) {
            log.error("DeepSeek API call failed", e);
            throw new BusinessException(ErrorCode.AI_SERVICE_ERROR);
        }
    }

    public ChatResponse chatCompletionWithRetry(ChatRequest request) {
        try {
            return chatCompletion(request);
        } catch (BusinessException e) {
            log.warn("First attempt failed, retrying...");
            try {
                Thread.sleep(2000);
                return chatCompletion(request);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                throw new BusinessException(ErrorCode.AI_SERVICE_ERROR);
            }
        }
    }

    public <T> T chatCompletionWithRetry(ChatRequest request, Class<T> responseType) {
        ChatResponse response = chatCompletionWithRetry(request);
        String content = response.getContent();
        if (content == null) {
            throw new BusinessException(ErrorCode.AI_RESPONSE_PARSE_ERROR);
        }
        try {
            // DeepSeek's json_object mode wraps content as a JSON string
            return objectMapper.readValue(content, responseType);
        } catch (Exception e) {
            log.error("Failed to parse AI response: {}", content, e);
            throw new BusinessException(ErrorCode.AI_RESPONSE_PARSE_ERROR);
        }
    }
}
