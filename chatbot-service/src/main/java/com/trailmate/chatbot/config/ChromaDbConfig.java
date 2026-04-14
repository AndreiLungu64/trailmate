package com.trailmate.chatbot.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class ChromaDbConfig {

    @Value("${chromadb.base-url}")
    private String baseUrl;

    @Value("${chromadb.collection-name}")
    private String collectionName;
}
