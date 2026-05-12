package com.knowledgebase.ai.client;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "deepseek")
public class DeepSeekProperties {
    private String apiKey;
    private String baseUrl = "https://api.deepseek.com/v1";
    private String model = "deepseek-chat";
    private Integer maxTokens = 4096;
    private Double temperatureClassify = 0.2;
    private Double temperatureTag = 0.3;
    private Double temperatureSummarize = 0.4;
    private Double temperatureQa = 0.7;
}
