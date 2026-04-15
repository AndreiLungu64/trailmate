package com.trailmate.chatbot.service;

import com.trailmate.chatbot.client.ChromaDbClient;
import com.trailmate.chatbot.client.GeminiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class TrailContextLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(TrailContextLoader.class);

    private final ChromaDbClient chromaDbClient;
    private final GeminiClient geminiClient;
    private final WebClient webClient;

    public TrailContextLoader(ChromaDbClient chromaDbClient,
                              GeminiClient geminiClient,
                              WebClient.Builder webClientBuilder,
                              @Value("${trail-service.base-url}") String trailServiceUrl) {
        this.chromaDbClient = chromaDbClient;
        this.geminiClient = geminiClient;
        this.webClient = webClientBuilder.baseUrl(trailServiceUrl).build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void run(String... args) {
        try {
            chromaDbClient.createCollectionIfNotExists();
            loadTrailsIntoChromaDb();
        } catch (Exception e) {
            logger.warn("Could not load trail context into ChromaDB: {}", e.getMessage());
            logger.warn("Make sure trail-service and ChromaDB are running");
        }
    }

    @SuppressWarnings("unchecked")
    private void loadTrailsIntoChromaDb() {
        List<Map<String, Object>> trails = webClient.get()
                .uri("/api/trails")
                .retrieve()
                .bodyToFlux(Map.class)
                .collectList()
                .map(list -> (List<Map<String, Object>>) (List<?>) list)
                .block();

        if (trails == null || trails.isEmpty()) {
            logger.info("No trails found to load into ChromaDB");
            return;
        }

        List<String> ids = new ArrayList<>();
        List<String> documents = new ArrayList<>();
        List<Map<String, String>> metadatas = new ArrayList<>();
        List<List<Float>> embeddings = new ArrayList<>();

        for (Map<String, Object> trail : trails) {
            String id = "trail-" + trail.get("id");
            String document = String.format(
                    "%s is a %s difficulty trail in the %s region. " +
                    "It is %.1f km long and takes %s. Best season: %s. %s",
                    trail.get("name"),
                    trail.get("difficulty"),
                    trail.get("region"),
                    ((Number) trail.get("lengthKm")).doubleValue(),
                    trail.get("estimatedDuration"),
                    trail.get("bestSeason"),
                    trail.get("description")
            );

            List<Float> embedding = geminiClient.embed(document);
            if (embedding.isEmpty()) {
                logger.warn("Skipping trail {} — empty embedding from Gemini", id);
                continue;
            }

            ids.add(id);
            documents.add(document);
            metadatas.add(Map.of(
                    "name", String.valueOf(trail.get("name")),
                    "region", String.valueOf(trail.get("region")),
                    "difficulty", String.valueOf(trail.get("difficulty"))
            ));
            embeddings.add(embedding);
        }

        chromaDbClient.addDocuments(ids, documents, metadatas, embeddings);
        logger.info("Attempted to load {} trails into ChromaDB", documents.size());
    }
}
