package com.bankmind.ai;

public record ProviderMetadata(
    String provider,
    String model,
    String embeddingProvider,
    int embeddingDimensions,
    boolean simulated
) {
}
