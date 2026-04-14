package com.trailmate.chatbot.client;

import com.trailmate.chatbot.config.ChromaDbConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
public class ChromaDbClient {

    private static final Logger logger = LoggerFactory.getLogger(ChromaDbClient.class);

    private static final String COLLECTIONS_BASE =
            "/api/v2/tenants/default_tenant/databases/default_database/collections";

    private final WebClient webClient;
    private final ChromaDbConfig chromaDbConfig;
    private String collectionId;

    public ChromaDbClient(ChromaDbConfig chromaDbConfig, WebClient.Builder webClientBuilder) {
        this.chromaDbConfig = chromaDbConfig;
        this.webClient = webClientBuilder.baseUrl(chromaDbConfig.getBaseUrl()).build();
    }

    @SuppressWarnings("unchecked")
    public void createCollectionIfNotExists() {
        try {
            Map<String, Object> body = Map.of(
                    "name", chromaDbConfig.getCollectionName(),
                    "get_or_create", true
            );

            Map<String, Object> response = webClient.post()
                    .uri(COLLECTIONS_BASE)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.get("id") != null) {
                this.collectionId = response.get("id").toString();
                logger.info("ChromaDB collection ready: {}", chromaDbConfig.getCollectionName());
            }
        } catch (Exception e) {
            logger.error("Failed to create ChromaDB collection: {}", e.getMessage());
        }
    }

    public void addDocuments(List<String> ids, List<String> documents,
                             List<Map<String, String>> metadatas,
                             List<List<Float>> embeddings) {
        if (collectionId == null) {
            createCollectionIfNotExists();
        }
        if (collectionId == null) {
            logger.warn("Cannot add documents: ChromaDB collection not available");
            return;
        }

        try {
            Map<String, Object> body = Map.of(
                    "ids", ids,
                    "documents", documents,
                    "metadatas", metadatas,
                    "embeddings", embeddings
            );

            webClient.post()
                    .uri(COLLECTIONS_BASE + "/{id}/add", collectionId)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

            logger.info("Added {} documents to ChromaDB", documents.size());
        } catch (Exception e) {
            logger.error("Failed to add documents to ChromaDB: {}", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public List<String> queryByEmbedding(List<Float> queryEmbedding, int nResults) {
        if (collectionId == null) {
            createCollectionIfNotExists();
        }
        if (collectionId == null) {
            return List.of();
        }

        try {
            Map<String, Object> body = Map.of(
                    "query_embeddings", List.of(queryEmbedding),
                    "n_results", nResults
            );

            Map<String, Object> response = webClient.post()
                    .uri(COLLECTIONS_BASE + "/{id}/query", collectionId)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.get("documents") != null) {
                List<List<String>> documents = (List<List<String>>) response.get("documents");
                if (!documents.isEmpty()) {
                    return documents.get(0);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to query ChromaDB: {}", e.getMessage());
        }

        return List.of();
    }
}
