package com.bankmind.citations;

public record Citation(
    String chunkId,
    String documentId,
    String documentName,
    String documentVersion,
    Integer pageNumber,
    String sectionTitle,
    String excerpt
) {
}
