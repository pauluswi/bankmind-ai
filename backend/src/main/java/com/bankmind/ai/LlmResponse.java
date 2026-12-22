package com.bankmind.ai;

import java.util.List;

public record LlmResponse(
    String answer,
    List<String> citedChunkIds,
    int inputTokens,
    int outputTokens
) {
    public LlmResponse {
        citedChunkIds = List.copyOf(citedChunkIds);
    }
}
