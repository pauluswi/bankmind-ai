package com.bankmind.ai;

public interface EmbeddingProvider {
    float[] generateEmbedding(String text);

    int getDimensions();

    String getProviderName();
}
