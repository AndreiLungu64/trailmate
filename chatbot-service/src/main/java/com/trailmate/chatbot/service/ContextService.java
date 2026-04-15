package com.trailmate.chatbot.service;

import com.trailmate.chatbot.client.ChromaDbClient;
import com.trailmate.chatbot.client.GeminiClient;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ContextService {

    private final ChromaDbClient chromaDbClient;
    private final GeminiClient geminiClient;

    public String getRelevantContext(String userMessage) {
        List<Float> queryEmbedding = geminiClient.embed(userMessage);
        if (queryEmbedding.isEmpty()) {
            return "";
        }
        List<String> results = chromaDbClient.queryByEmbedding(queryEmbedding, 3);

        if (results.isEmpty()) {
            return "";
        }

        StringBuilder context = new StringBuilder("Relevant trail information:\n");
        for (String doc : results) {
            context.append("- ").append(doc).append("\n");
        }
        return context.toString();
    }
}
