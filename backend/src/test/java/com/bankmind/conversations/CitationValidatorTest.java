package com.bankmind.conversations;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.bankmind.ai.LlmResponse;
import com.bankmind.retrieval.RetrievedEvidence;

class CitationValidatorTest {
    @Test
    void exposesOnlyCitationsThatMatchRetrievedEvidence() {
        var evidence = new RetrievedEvidence(
            "chunk-1", "DOC-001", "Corporate KYC Policy", "version-id-1", "2.1",
            null, "Verification", "Verify submitted documents independently.", 0.8
        );
        var response = new LlmResponse("Answer", List.of("chunk-1", "fabricated-chunk"), 20, 5);

        var citations = new CitationValidator().validate(response, List.of(evidence));

        assertEquals(1, citations.size());
        assertEquals("DOC-001", citations.getFirst().documentId());
        assertEquals("2.1", citations.getFirst().documentVersion());
    }
}
