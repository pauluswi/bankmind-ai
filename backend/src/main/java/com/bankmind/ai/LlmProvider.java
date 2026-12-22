package com.bankmind.ai;

public interface LlmProvider {
    LlmResponse generate(LlmRequest request);

    ProviderMetadata getMetadata();
}
