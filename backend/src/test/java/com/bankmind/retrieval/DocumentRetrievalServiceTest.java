package com.bankmind.retrieval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.bankmind.ai.MockEmbeddingProvider;
import com.bankmind.documents.DocumentChunker;
import com.bankmind.documents.DocumentClassification;
import com.bankmind.documents.DocumentStatus;
import com.bankmind.documents.DocumentVersion;
import com.bankmind.documents.InMemoryDocumentRepository;
import com.bankmind.documents.KnowledgeDocument;
import com.bankmind.identity.DocumentAccessPolicy;
import com.bankmind.identity.DocumentCategory;
import com.bankmind.identity.Role;

class DocumentRetrievalServiceTest {
    @Test
    void returnsOnlyAuthorizedActiveVersionChunks() {
        var repository = new InMemoryDocumentRepository();
        var chunker = new DocumentChunker();
        var kycRoles = Set.of(Role.ADMIN, Role.CUSTOMER_SERVICE);
        var lendingRoles = Set.of(Role.ADMIN, Role.CREDIT_OFFICER);
        repository.create(document(
            "DOC-KYC", "Corporate KYC Policy", DocumentCategory.KYC, kycRoles, DocumentClassification.INTERNAL,
            version(chunker, "DOC-KYC", "2.1", "Corporate customer onboarding requires independent verification.", kycRoles,
                DocumentClassification.INTERNAL, DocumentStatus.ACTIVE),
            version(chunker, "DOC-KYC", "1.0", "Corporate customer onboarding legacy rules.", kycRoles,
                DocumentClassification.INTERNAL, DocumentStatus.SUPERSEDED)
        ));
        repository.create(document(
            "DOC-CREDIT", "Credit Risk Procedures", DocumentCategory.LENDING, lendingRoles,
            DocumentClassification.CONFIDENTIAL,
            version(chunker, "DOC-CREDIT", "1.0", "Credit risk assessment includes repayment capacity.", lendingRoles,
                DocumentClassification.CONFIDENTIAL, DocumentStatus.ACTIVE)
        ));

        var retrieval = new DocumentRetrievalService(
            repository, new DocumentAccessPolicy(), new MockEmbeddingProvider(128), "HYBRID", 5, 0.08
        );

        List<RetrievedEvidence> results = retrieval.search(
            Role.CUSTOMER_SERVICE, "corporate customer onboarding verification"
        );

        assertEquals(1, results.size());
        assertEquals("DOC-KYC", results.getFirst().documentId());
        assertEquals("2.1", results.getFirst().documentVersion());
        assertTrue(retrieval.search(Role.CUSTOMER_SERVICE, "credit risk assessment repayment capacity").isEmpty());
    }

    @Test
    void returnsNoEvidenceForAnUnrelatedQuestion() {
        var repository = new InMemoryDocumentRepository();
        var chunker = new DocumentChunker();
        Set<Role> roles = Set.of(Role.ADMIN, Role.CUSTOMER_SERVICE);
        repository.create(document(
            "DOC-KYC", "Corporate KYC Policy", DocumentCategory.KYC, roles,
            DocumentClassification.INTERNAL,
            version(chunker, "DOC-KYC", "2.1", "Corporate customer onboarding requires verification.", roles,
                DocumentClassification.INTERNAL, DocumentStatus.ACTIVE)
        ));
        var retrieval = new DocumentRetrievalService(
            repository, new DocumentAccessPolicy(), new MockEmbeddingProvider(128), "HYBRID", 5, 0.08
        );

        assertTrue(retrieval.search(Role.CUSTOMER_SERVICE, "fictional underwater branch procedure").isEmpty());
    }

    private KnowledgeDocument document(
        String id,
        String name,
        DocumentCategory category,
        Set<Role> roles,
        DocumentClassification classification,
        DocumentVersion... versions
    ) {
        return new KnowledgeDocument(id, name, category, classification, "Demo Department", roles, List.of(versions));
    }

    private DocumentVersion version(
        DocumentChunker chunker,
        String documentId,
        String version,
        String content,
        Set<Role> roles,
        DocumentClassification classification,
        DocumentStatus status
    ) {
        return DocumentVersion.create(
            version, LocalDate.of(2025, 1, 1), null, "text/markdown", content,
            chunker.chunk(documentId, content, classification, roles)
        ).withStatus(status);
    }
}
