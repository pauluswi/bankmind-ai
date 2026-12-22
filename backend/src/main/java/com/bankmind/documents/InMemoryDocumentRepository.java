package com.bankmind.documents;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryDocumentRepository {
    private final LinkedHashMap<String, KnowledgeDocument> documents = new LinkedHashMap<>();

    public synchronized List<KnowledgeDocument> findAll() {
        return documents.values().stream()
            .sorted(Comparator.comparing(KnowledgeDocument::documentId))
            .toList();
    }

    public synchronized Optional<KnowledgeDocument> findById(String documentId) {
        return Optional.ofNullable(documents.get(documentId));
    }

    public synchronized KnowledgeDocument create(KnowledgeDocument document) {
        if (documents.containsKey(document.documentId())) {
            throw new IllegalArgumentException("A document with this identifier already exists.");
        }
        documents.put(document.documentId(), document);
        return document;
    }

    public synchronized KnowledgeDocument updateMetadata(String documentId, DocumentMetadataRequest metadata) {
        KnowledgeDocument document = getOrThrow(documentId);
        List<DocumentVersion> versions = document.versions().stream()
            .map(version -> new DocumentVersion(
                version.versionId(), version.version(), version.effectiveDate(), version.expiryDate(),
                version.status(), version.processingStatus(), version.contentType(), version.createdAt(),
                version.extractedText(),
                version.chunks().stream().map(chunk -> new IngestionChunk(
                    chunk.chunkId(), chunk.documentId(), chunk.documentVersionId(), chunk.sequence(),
                    chunk.pageNumber(), chunk.sectionTitle(), metadata.classification(),
                    metadata.allowedRoles(), chunk.content()
                )).toList()
            ))
            .toList();
        KnowledgeDocument updated = document.withMetadata(metadata).withVersions(versions);
        documents.put(documentId, updated);
        return updated;
    }

    public synchronized KnowledgeDocument addVersion(String documentId, DocumentVersion version) {
        KnowledgeDocument document = getOrThrow(documentId);
        boolean duplicate = document.versions().stream()
            .anyMatch(existing -> existing.version().equalsIgnoreCase(version.version()));
        if (duplicate) {
            throw new IllegalArgumentException("That document version already exists.");
        }
        List<DocumentVersion> versions = new ArrayList<>(document.versions());
        versions.add(version);
        KnowledgeDocument updated = document.withVersions(versions);
        documents.put(documentId, updated);
        return updated;
    }

    public synchronized KnowledgeDocument activate(String documentId, String versionId) {
        KnowledgeDocument document = getOrThrow(documentId);
        DocumentVersion target = document.versions().stream()
            .filter(version -> version.versionId().equals(versionId))
            .findFirst()
            .orElseThrow(() -> new DocumentNotFoundException("Document version not found."));
        if (target.processingStatus() != ProcessingStatus.COMPLETED) {
            throw new IllegalStateException("Only successfully processed document versions can be activated.");
        }
        if (target.effectiveDate().isAfter(java.time.LocalDate.now())) {
            throw new IllegalStateException("A document version cannot be activated before its effective date.");
        }
        if (target.expiryDate() != null && target.expiryDate().isBefore(java.time.LocalDate.now())) {
            throw new IllegalStateException("An expired document version cannot be activated.");
        }

        List<DocumentVersion> versions = document.versions().stream()
            .map(version -> version.versionId().equals(versionId)
                ? version.withStatus(DocumentStatus.ACTIVE)
                : version.status() == DocumentStatus.ACTIVE
                    ? version.withStatus(DocumentStatus.SUPERSEDED)
                    : version)
            .toList();
        KnowledgeDocument updated = document.withVersions(versions);
        documents.put(documentId, updated);
        return updated;
    }

    public synchronized KnowledgeDocument deactivate(String documentId) {
        KnowledgeDocument document = getOrThrow(documentId);
        List<DocumentVersion> versions = document.versions().stream()
            .map(version -> version.status() == DocumentStatus.ACTIVE
                ? version.withStatus(DocumentStatus.DRAFT)
                : version)
            .toList();
        KnowledgeDocument updated = document.withVersions(versions);
        documents.put(documentId, updated);
        return updated;
    }

    public synchronized void clear() {
        documents.clear();
    }

    private KnowledgeDocument getOrThrow(String documentId) {
        return findById(documentId)
            .orElseThrow(() -> new DocumentNotFoundException("Document not found."));
    }
}
