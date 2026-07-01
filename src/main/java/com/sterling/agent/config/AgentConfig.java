package com.sterling.agent.config;

import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.store.memory.chat.InMemoryChatMemoryStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Duration;

@Configuration
public class AgentConfig {

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ollama.model.name:qwen2.5:3b}")
    private String modelName;

    @Value("${agent.memory.max-messages:20}")
    private int maxMessages;

    @Bean
    public OllamaChatModel chatModel() {
        return OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(modelName)
                .temperature(0.1)          // very low = consistent, deterministic responses
                .timeout(Duration.ofSeconds(300))  // 5 min – handles slow multi-tool queries
                .numPredict(512)           // limit output tokens – faster responses
                .build();
    }

    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        InMemoryChatMemoryStore store = new InMemoryChatMemoryStore();
        return memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(20)
                .chatMemoryStore(store)
                .build();
    }
}
