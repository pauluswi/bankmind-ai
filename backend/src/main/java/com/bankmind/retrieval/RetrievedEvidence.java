package com.bankmind.retrieval;

public record RetrievedEvidence(
    String chunkId,
    String documentId,
    String documentName,
    String documentVersionId,
    String documentVersion,
    Integer pageNumber,
    String sectionTitle,
    String content,
    double score
) {
}
