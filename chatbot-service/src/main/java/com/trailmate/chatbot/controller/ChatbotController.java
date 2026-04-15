package com.trailmate.chatbot.controller;

import com.trailmate.chatbot.dto.ChatRequest;
import com.trailmate.chatbot.dto.ChatResponse;
import com.trailmate.chatbot.mcp.McpServer;
import com.trailmate.chatbot.mcp.McpTool;
import com.trailmate.chatbot.service.ChatbotService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
public class ChatbotController {

    private final ChatbotService chatbotService;
    private final McpServer mcpServer;

    @PostMapping("/api/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        return ResponseEntity.ok(chatbotService.chat(request));
    }

    @GetMapping("/api/mcp/tools")
    public ResponseEntity<List<McpTool>> listTools() {
        return ResponseEntity.ok(mcpServer.listTools());
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/api/mcp/tools/call")
    public ResponseEntity<Object> callTool(@RequestBody Map<String, Object> request) {
        String toolName = (String) request.get("name");
        Map<String, Object> arguments = (Map<String, Object>) request.getOrDefault("arguments", Map.of());
        Object result = mcpServer.callTool(toolName, arguments);
        return ResponseEntity.ok(result);
    }
}
