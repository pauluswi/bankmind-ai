package com.bankmind.documents;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class DocumentTextExtractorTest {
    private final DocumentTextExtractor extractor = new DocumentTextExtractor();

    @Test
    void extractsAndNormalizesMarkdown() {
        var file = new MockMultipartFile(
            "file", "policy.md", "text/markdown",
            "# Policy\r\n\r\n  Verify records.  \r\n".getBytes(StandardCharsets.UTF_8)
        );

        var extracted = extractor.extract(file);

        assertTrue(extracted.text().contains("# Policy"));
        assertTrue(extracted.text().contains("Verify records."));
        assertTrue(extracted.contentType().startsWith("text/"));
    }

    @Test
    void rejectsUnsupportedFileTypes() {
        var file = new MockMultipartFile(
            "file", "policy.exe", "application/octet-stream", new byte[] {1}
        );

        assertThrows(IllegalArgumentException.class, () -> extractor.extract(file));
    }
}
