package com.bankmind.conversations;

import java.util.List;

import com.bankmind.ai.ProviderMetadata;
import com.bankmind.citations.Citation;

public record ChatAnswer(
    String answer,
    AnswerStatus status,
    List<Citation> citations,
    ProviderMetadata provider,
    int inputTokens,
    int outputTokens
) {
    public ChatAnswer {
        citations = List.copyOf(citations);
    }
}
