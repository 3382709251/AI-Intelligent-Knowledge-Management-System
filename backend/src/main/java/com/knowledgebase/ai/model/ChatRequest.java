package com.knowledgebase.ai.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatRequest {

    private String model;
    private List<Message> messages;

    @JsonProperty("max_tokens")
    private Integer maxTokens;

    private Double temperature;

    @JsonProperty("response_format")
    private Map<String, String> responseFormat;

    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Message {
        private String role;
        private String content;
    }

    public static ChatRequest of(String model, String systemPrompt, String userPrompt,
                                  int maxTokens, double temperature, boolean jsonMode) {
        ChatRequestBuilder builder = ChatRequest.builder()
                .model(model)
                .messages(List.of(
                        Message.builder().role("system").content(systemPrompt).build(),
                        Message.builder().role("user").content(userPrompt).build()
                ))
                .maxTokens(maxTokens)
                .temperature(temperature);

        if (jsonMode) {
            builder.responseFormat(Map.of("type", "json_object"));
        }
        return builder.build();
    }
}
