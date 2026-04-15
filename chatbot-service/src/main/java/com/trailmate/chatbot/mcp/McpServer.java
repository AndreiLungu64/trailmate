package com.trailmate.chatbot.mcp;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

@Component
public class McpServer {

    private static final Logger logger = LoggerFactory.getLogger(McpServer.class);

    private final WebClient trailServiceClient;
    private final Map<String, McpTool> tools = new LinkedHashMap<>();

    public McpServer(WebClient.Builder webClientBuilder,
                     @Value("${trail-service.base-url}") String trailServiceUrl) {
        this.trailServiceClient = webClientBuilder.baseUrl(trailServiceUrl).build();
    }

    @PostConstruct
    public void registerTools() {
        tools.put("search_trails", McpTool.builder()
                .name("search_trails")
                .description("Search hiking trails by keyword, region, or difficulty")
                .inputSchema(Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "keyword", Map.of("type", "string", "description", "Search keyword for trail name"),
                                "region", Map.of("type", "string", "description", "Mountain region name"),
                                "difficulty", Map.of("type", "string", "description", "Trail difficulty: Easy, Medium, or Hard")
                        )
                ))
                .handler(this::handleSearchTrails)
                .build());

        tools.put("get_trail_details", McpTool.builder()
                .name("get_trail_details")
                .description("Get full details of a specific trail by its ID")
                .inputSchema(Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "trailId", Map.of("type", "integer", "description", "The trail ID")
                        ),
                        "required", List.of("trailId")
                ))
                .handler(this::handleGetTrailDetails)
                .build());

        logger.info("Registered {} MCP tools", tools.size());
    }

    public List<McpTool> listTools() {
        return new ArrayList<>(tools.values());
    }

    public Object callTool(String toolName, Map<String, Object> arguments) {
        McpTool tool = tools.get(toolName);
        if (tool == null) {
            return Map.of("error", "Unknown tool: " + toolName);
        }
        return tool.getHandler().apply(arguments);
    }

    @SuppressWarnings("unchecked")
    private Object handleSearchTrails(Map<String, Object> args) {
        String keyword = (String) args.getOrDefault("keyword", "");
        String region = (String) args.get("region");
        String difficulty = (String) args.get("difficulty");

        if (region != null && !region.isEmpty()) {
            return trailServiceClient.get()
                    .uri("/api/trails/region/{region}", region)
                    .retrieve()
                    .bodyToMono(List.class)
                    .block();
        }

        if (difficulty != null && !difficulty.isEmpty()) {
            return trailServiceClient.get()
                    .uri("/api/trails/difficulty/{difficulty}", difficulty)
                    .retrieve()
                    .bodyToMono(List.class)
                    .block();
        }

        if (keyword != null && !keyword.isEmpty()) {
            return trailServiceClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/trails/search")
                            .queryParam("keyword", keyword)
                            .build())
                    .retrieve()
                    .bodyToMono(List.class)
                    .block();
        }

        return trailServiceClient.get()
                .uri("/api/trails")
                .retrieve()
                .bodyToMono(List.class)
                .block();
    }

    private Object handleGetTrailDetails(Map<String, Object> args) {
        Object trailIdObj = args.get("trailId");
        if (trailIdObj == null) {
            return Map.of("error", "trailId is required");
        }

        Long trailId = trailIdObj instanceof Number
                ? ((Number) trailIdObj).longValue()
                : Long.parseLong(trailIdObj.toString());

        return trailServiceClient.get()
                .uri("/api/trails/{id}", trailId)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
}
