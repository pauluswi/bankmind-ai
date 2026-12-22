package com.bankmind.documents;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import com.bankmind.identity.DocumentCategory;
import com.bankmind.identity.Role;

public final class DocumentDtos {
    private DocumentDtos() {
    }

    public record VersionResponse(
        String versionId,
        String version,
        LocalDate effectiveDate,
        LocalDate expiryDate,
        DocumentStatus status,
        ProcessingStatus processingStatus,
        int chunkCount,
        String contentType,
        Instant createdAt
    ) {
        static VersionResponse from(DocumentVersion version) {
            return new VersionResponse(
                version.versionId(), version.version(), version.effectiveDate(), version.expiryDate(),
                version.status(), version.processingStatus(), version.chunks().size(),
                version.contentType(), version.createdAt()
            );
        }
    }

    public record DocumentResponse(
        String documentId,
        String documentName,
        DocumentCategory category,
        DocumentClassification classification,
        String owner,
        Set<Role> allowedRoles,
        List<VersionResponse> versions
    ) {
        static DocumentResponse from(KnowledgeDocument document) {
            return new DocumentResponse(
                document.documentId(), document.documentName(), document.category(),
                document.classification(), document.owner(), document.allowedRoles(),
                document.versions().stream().map(VersionResponse::from).toList()
            );
        }
    }
}
