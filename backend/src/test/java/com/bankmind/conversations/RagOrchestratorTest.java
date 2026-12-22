package com.bankmind.conversations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import com.bankmind.ai.LlmProvider;
import com.bankmind.ai.LlmRequest;
import com.bankmind.ai.LlmResponse;
import com.bankmind.ai.MockEmbeddingProvider;
import com.bankmind.ai.ProviderMetadata;
import com.bankmind.documents.DocumentChunker;
import com.bankmind.documents.DocumentClassification;
import com.bankmind.documents.DocumentStatus;
import com.bankmind.documents.InMemoryDocumentRepository;
import com.bankmind.documents.DocumentVersion;
import com.bankmind.documents.KnowledgeDocument;
import com.bankmind.identity.DocumentAccessPolicy;
import com.bankmind.identity.DocumentCategory;
import com.bankmind.identity.Role;
import com.bankmind.retrieval.DocumentRetrievalService;

class RagOrchestratorTest {
    @Test
    void abstainsWithoutCallingTheLlmWhenNoAuthorizedEvidenceExists() {
        var provider = new CountingLlmProvider();
        var retrieval = new DocumentRetrievalService(
            new InMemoryDocumentRepository(), new DocumentAccessPolicy(),
            new MockEmbeddingProvider(128), "HYBRID", 5, 0.08
        );
        var rag = new RagOrchestrator(retrieval, provider, new CitationValidator());

        ChatAnswer answer = rag.answer(Role.CUSTOMER_SERVICE, "unsupported banking procedure", "");

        assertEquals(AnswerStatus.INSUFFICIENT_EVIDENCE, answer.status());
        assertTrue(answer.citations().isEmpty());
        assertEquals(0, provider.calls);
    }

    @Test
    void abstainsWhenTheLlmReturnsOnlyUnverifiedCitations() {
        var repository = new InMemoryDocumentRepository();
        Set<Role> roles = Set.of(Role.ADMIN, Role.CUSTOMER_SERVICE);
        String text = "Corporate customer onboarding requires independent verification.";
        var chunker = new DocumentChunker();
        var version = DocumentVersion.create(
            "1.0", LocalDate.of(2025, 1, 1), null, "text/markdown", text,
            chunker.chunk("DOC-TEST", text, DocumentClassification.INTERNAL, roles)
        ).withStatus(DocumentStatus.ACTIVE);
        repository.create(new KnowledgeDocument(
            "DOC-TEST", "Test KYC Policy", DocumentCategory.KYC, DocumentClassification.INTERNAL,
            "Demo", roles, List.of(version)
        ));
        var provider = new CountingLlmProvider();
        provider.citationId = "not-retrieved";
        var retrieval = new DocumentRetrievalService(
            repository, new DocumentAccessPolicy(), new MockEmbeddingProvider(128), "HYBRID", 5, 0.08
        );
        var rag = new RagOrchestrator(retrieval, provider, new CitationValidator());

        ChatAnswer answer = rag.answer(Role.CUSTOMER_SERVICE, "corporate customer onboarding verification", "");

        assertEquals(AnswerStatus.INSUFFICIENT_EVIDENCE, answer.status());
        assertTrue(answer.citations().isEmpty());
        assertEquals(1, provider.calls);
    }

    private static class CountingLlmProvider implements LlmProvider {
        private int calls;
        private String citationId;

        @Override
        public LlmResponse generate(LlmRequest request) {
            calls++;
            return new LlmResponse("not expected", citationId == null ? List.of() : List.of(citationId), 0, 0);
        }

        @Override
        public ProviderMetadata getMetadata() {
            return new ProviderMetadata("MOCK", "test", "MOCK_HASHING", 128, true);
        }
    }
}
