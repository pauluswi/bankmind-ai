package com.bankmind.ai;

import java.util.List;

import com.bankmind.retrieval.RetrievedEvidence;

public record LlmRequest(
    String question,
    String conversationContext,
    String systemInstruction,
    List<RetrievedEvidence> evidence
) {
    public LlmRequest {
        evidence = List.copyOf(evidence);
    }
}
