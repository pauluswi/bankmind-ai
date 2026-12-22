package com.bankmind.documents;

import java.util.Set;

import com.bankmind.identity.Role;

public record IngestionChunk(
    String chunkId,
    String documentId,
    String documentVersionId,
    int sequence,
    Integer pageNumber,
    String sectionTitle,
    DocumentClassification classification,
    Set<Role> allowedRoles,
    String content
) {
    public IngestionChunk {
        allowedRoles = Set.copyOf(allowedRoles);
    }
}
