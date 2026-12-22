package com.bankmind.documents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.bankmind.identity.Role;

class DocumentChunkerTest {
    private final DocumentChunker chunker = new DocumentChunker();

    @Test
    void retainsSectionsAndAccessMetadataOnEachChunk() {
        var chunks = chunker.chunk(
            "DOC-TEST",
            "# Customer Identification\nProvide valid registration records.\n\n# Review\nVerify records independently.",
            DocumentClassification.CONFIDENTIAL,
            Set.of(Role.COMPLIANCE_OFFICER)
        );

        assertEquals(2, chunks.size());
        assertEquals("Customer Identification", chunks.get(0).sectionTitle());
        assertEquals("Review", chunks.get(1).sectionTitle());
        assertEquals(Set.of(Role.COMPLIANCE_OFFICER), chunks.get(0).allowedRoles());
        assertTrue(chunks.stream().allMatch(chunk -> chunk.classification() == DocumentClassification.CONFIDENTIAL));
    }

    @Test
    void splitsLongTextIntoBoundedChunks() {
        String text = "policy ".repeat(400);

        var chunks = chunker.chunk(
            "DOC-LONG", text, DocumentClassification.INTERNAL, Set.of(Role.ADMIN)
        );

        assertTrue(chunks.size() > 1);
        assertTrue(chunks.stream().allMatch(chunk -> chunk.content().length() <= 900));
        assertEquals(1, chunks.getFirst().sequence());
    }
}
