package com.trailmate.chatbot.mcp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.util.Map;
import java.util.function.Function;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class McpTool {

    private String name;
    private String description;
    private Map<String, Object> inputSchema;

    @JsonIgnore
    private Function<Map<String, Object>, Object> handler;
}
