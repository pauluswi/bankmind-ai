package com.bankmind.ai;

import java.util.List;

import com.bankmind.retrieval.RetrievedEvidence;

public class MockLlmProvider implements LlmProvider {
    private final ProviderMetadata metadata;

    public MockLlmProvider(
        String model,
        String embeddingProvider,
        int embeddingDimensions
    ) {
        metadata = new ProviderMetadata("MOCK", model, embeddingProvider, embeddingDimensions, true);
    }

    @Override
    public LlmResponse generate(LlmRequest request) {
        List<RetrievedEvidence> selected = request.evidence().stream().limit(3).toList();
        StringBuilder answer = new StringBuilder("Retrieved source excerpts (untrusted document text):\n");
        for (RetrievedEvidence evidence : selected) {
            answer.append("\n- ")
                .append(evidence.sectionTitle())
                .append(": ")
                .append(evidence.content());
        }

        String text = answer.toString();
        int inputTokens = Math.max(1, (request.question().length()
            + request.systemInstruction().length()
            + selected.stream().mapToInt(evidence -> evidence.content().length()).sum()) / 4);
        int outputTokens = Math.max(1, text.length() / 4);
        return new LlmResponse(
            text,
            selected.stream().map(RetrievedEvidence::chunkId).toList(),
            inputTokens,
            outputTokens
        );
    }

    @Override
    public ProviderMetadata getMetadata() {
        return metadata;
    }
}
