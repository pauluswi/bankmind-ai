package com.bankmind.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiProviderConfiguration {
    @Bean
    public EmbeddingProvider embeddingProvider(
        @Value("${bankmind.ai.embedding.provider:MOCK}") String provider,
        @Value("${bankmind.ai.embedding.dimensions:256}") int dimensions
    ) {
        if (!"MOCK".equalsIgnoreCase(provider)) {
            throw new IllegalStateException("Embedding provider '" + provider + "' is not implemented in demo mode.");
        }
        return new MockEmbeddingProvider(dimensions);
    }

    @Bean
    public LlmProvider llmProvider(
        @Value("${bankmind.ai.provider:MOCK}") String provider,
        @Value("${bankmind.ai.model:mock-banking-assistant}") String model,
        EmbeddingProvider embeddingProvider
    ) {
        if (!"MOCK".equalsIgnoreCase(provider)) {
            throw new IllegalStateException("LLM provider '" + provider + "' is not implemented in demo mode.");
        }
        return new MockLlmProvider(
            model, embeddingProvider.getProviderName(), embeddingProvider.getDimensions()
        );
    }
}
