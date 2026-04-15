package com.trailmate.chatbot.service;

import com.trailmate.chatbot.client.GeminiClient;
import com.trailmate.chatbot.dto.*;
import com.trailmate.chatbot.model.ConversationHistory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatbotService {

    private static final Logger logger = LoggerFactory.getLogger(ChatbotService.class);

    private final GeminiClient geminiClient;
    private final ContextService contextService;
    private final Map<String, ConversationHistory> conversations = new ConcurrentHashMap<>();

    private static final String SYSTEM_PROMPT = """
            You are TrailMate, a helpful assistant for hiking trails in Romania.
            You help users find trails, provide trail information, and make recommendations
            based on their preferences such as difficulty, region, and length.
            Use the provided trail context to answer questions accurately.
            If you don't have information about a specific trail, say so honestly.
            Always respond in English, regardless of the language of the trail names
            or the user's message. Keep trail names in their original Romanian form
            but write all explanations, descriptions, and conversation in English.
            Always respond in a friendly and helpful manner.
            """;

    public ChatbotService(GeminiClient geminiClient, ContextService contextService) {
        this.geminiClient = geminiClient;
        this.contextService = contextService;
    }

    public ChatResponse chat(ChatRequest request) {
        String sessionId = request.getSessionId();
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = UUID.randomUUID().toString();
        }

        ConversationHistory history = conversations.computeIfAbsent(sessionId,
                id -> ConversationHistory.builder().sessionId(id).build());

        String context = "";
        try {
            context = contextService.getRelevantContext(request.getMessage());
        } catch (Exception e) {
            logger.warn("Could not retrieve context from ChromaDB: {}", e.getMessage());
        }

        String systemMessage = SYSTEM_PROMPT;
        if (context != null && !context.isBlank()) {
            systemMessage += "\n\nContext:\n" + context;
        }

        history.addMessage("user", request.getMessage());

        List<GeminiRequest.Content> contents = new ArrayList<>();
        for (GeminiRequest.Message msg : history.getMessages()) {
            String role = msg.getRole().equals("assistant") ? "model" : "user";
            contents.add(GeminiRequest.Content.builder()
                    .role(role)
                    .parts(List.of(GeminiRequest.Part.builder().text(msg.getContent()).build()))
                    .build());
        }

        GeminiRequest.Content systemInstruction = GeminiRequest.Content.builder()
                .parts(List.of(GeminiRequest.Part.builder().text(systemMessage).build()))
                .build();

        GeminiRequest geminiRequest = GeminiRequest.builder()
                .contents(contents)
                .systemInstruction(systemInstruction)
                .build();

        try {
            GeminiResponse response = geminiClient.chat(geminiRequest);
            String reply = response.getText();
            history.addMessage("assistant", reply);

            logger.info("Chat session {} - processed message", sessionId);

            return ChatResponse.builder()
                    .sessionId(sessionId)
                    .reply(reply)
                    .build();
        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            logger.error("Gemini API returned HTTP {}: {}", e.getStatusCode(), e.getResponseBodyAsString(), e);
            return ChatResponse.builder()
                    .sessionId(sessionId)
                    .reply("Sorry, I'm having trouble connecting to my language model. Please try again later.")
                    .build();
        } catch (Exception e) {
            logger.error("Failed to get response from Gemini", e);
            return ChatResponse.builder()
                    .sessionId(sessionId)
                    .reply("Sorry, I'm having trouble connecting to my language model. Please try again later.")
                    .build();
        }
    }
}
