package com.bankmind.documents;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.bankmind.identity.Role;

public record DocumentVersion(
    String versionId,
    String version,
    LocalDate effectiveDate,
    LocalDate expiryDate,
    DocumentStatus status,
    ProcessingStatus processingStatus,
    String contentType,
    Instant createdAt,
    String extractedText,
    List<IngestionChunk> chunks
) {
    public DocumentVersion {
        chunks = List.copyOf(chunks);
    }

    public static DocumentVersion create(
        String version,
        LocalDate effectiveDate,
        LocalDate expiryDate,
        String contentType,
        String extractedText,
        List<IngestionChunk> chunks
    ) {
        String versionId = java.util.UUID.randomUUID().toString();
        List<IngestionChunk> versionChunks = chunks.stream()
            .map(chunk -> new IngestionChunk(
                chunk.chunkId(), chunk.documentId(), versionId, chunk.sequence(), chunk.pageNumber(),
                chunk.sectionTitle(), chunk.classification(), chunk.allowedRoles(), chunk.content()
            ))
            .toList();
        return new DocumentVersion(
            versionId,
            version,
            effectiveDate,
            expiryDate,
            DocumentStatus.DRAFT,
            ProcessingStatus.COMPLETED,
            contentType,
            Instant.now(),
            extractedText,
            versionChunks
        );
    }

    public DocumentVersion withStatus(DocumentStatus newStatus) {
        return new DocumentVersion(
            versionId, version, effectiveDate, expiryDate, newStatus, processingStatus,
            contentType, createdAt, extractedText, chunks
        );
    }
}
