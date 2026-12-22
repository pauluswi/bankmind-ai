package com.bankmind.documents;

import java.util.List;
import java.util.Set;

import com.bankmind.identity.DocumentCategory;
import com.bankmind.identity.Role;

public record KnowledgeDocument(
    String documentId,
    String documentName,
    DocumentCategory category,
    DocumentClassification classification,
    String owner,
    Set<Role> allowedRoles,
    List<DocumentVersion> versions
) {
    public KnowledgeDocument {
        allowedRoles = Set.copyOf(allowedRoles);
        versions = List.copyOf(versions);
    }

    public KnowledgeDocument withVersions(List<DocumentVersion> updatedVersions) {
        return new KnowledgeDocument(
            documentId, documentName, category, classification, owner, allowedRoles, updatedVersions
        );
    }

    public KnowledgeDocument withMetadata(DocumentMetadataRequest metadata) {
        return new KnowledgeDocument(
            documentId,
            metadata.documentName(),
            metadata.category(),
            metadata.classification(),
            metadata.owner(),
            metadata.allowedRoles(),
            versions
        );
    }
}
