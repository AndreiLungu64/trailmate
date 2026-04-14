package com.trailmate.chatbot.client;

import com.trailmate.chatbot.config.GeminiConfig;
import com.trailmate.chatbot.dto.GeminiRequest;
import com.trailmate.chatbot.dto.GeminiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
public class GeminiClient {

    private static final Logger logger = LoggerFactory.getLogger(GeminiClient.class);

    private final WebClient webClient;
    private final GeminiConfig geminiConfig;

    public GeminiClient(GeminiConfig geminiConfig, WebClient.Builder webClientBuilder) {
        this.geminiConfig = geminiConfig;
        this.webClient = webClientBuilder
                .baseUrl("https://generativelanguage.googleapis.com")
                .build();
    }

    public GeminiResponse chat(GeminiRequest request) {
        logger.info("Sending chat request to Gemini model: {}", geminiConfig.getModel());

        return webClient.post()
                .uri("/v1beta/models/{model}:generateContent?key={key}",
                        geminiConfig.getModel(), geminiConfig.getApiKey())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GeminiResponse.class)
                .block();
    }

    @SuppressWarnings("unchecked")
    public List<Float> embed(String text) {
        Map<String, Object> body = Map.of(
                "model", "models/gemini-embedding-001",
                "content", Map.of("parts", List.of(Map.of("text", text)))
        );

        Map<String, Object> response = webClient.post()
                .uri("/v1beta/models/gemini-embedding-001:embedContent?key={key}",
                        geminiConfig.getApiKey())
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null || response.get("embedding") == null) {
            return List.of();
        }
        Map<String, Object> embedding = (Map<String, Object>) response.get("embedding");
        return (List<Float>) embedding.get("values");
    }
}
