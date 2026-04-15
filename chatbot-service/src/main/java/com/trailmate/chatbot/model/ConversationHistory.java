package com.trailmate.chatbot.model;

import com.trailmate.chatbot.dto.GeminiRequest;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversationHistory {

    private String sessionId;

    @Builder.Default
    private List<GeminiRequest.Message> messages = new ArrayList<>();

    public void addMessage(String role, String content) {
        messages.add(GeminiRequest.Message.builder()
                .role(role)
                .content(content)
                .build());
    }
}
