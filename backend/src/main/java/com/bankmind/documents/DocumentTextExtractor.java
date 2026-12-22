package com.bankmind.documents;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;

import org.apache.tika.Tika;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class DocumentTextExtractor {
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(".pdf", ".docx", ".txt", ".md", ".markdown");
    private final Tika tika = new Tika();

    public ExtractedDocument extract(MultipartFile file) {
        String filename = safeFilename(file.getOriginalFilename());
        String extension = filename.substring(filename.lastIndexOf('.')).toLowerCase(Locale.ROOT);
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Supported document formats are PDF, DOCX, TXT, and Markdown.");
        }
        if (file.isEmpty()) {
            throw new IllegalArgumentException("The uploaded document is empty.");
        }

        try {
            byte[] content = file.getBytes();
            String text = tika.parseToString(new ByteArrayInputStream(content));
            String normalized = text.replace("\r\n", "\n").replace('\r', '\n')
                .lines().map(String::strip).filter(line -> !line.isEmpty())
                .reduce((first, second) -> first + "\n\n" + second)
                .orElse("");
            if (normalized.isBlank()) {
                throw new IllegalArgumentException("No readable text was extracted from the document.");
            }
            return new ExtractedDocument(normalized, tika.detect(content, filename));
        } catch (IOException | org.apache.tika.exception.TikaException exception) {
            throw new IllegalArgumentException("The uploaded document could not be processed.", exception);
        }
    }

    private String safeFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new IllegalArgumentException("A filename is required.");
        }
        String normalized = originalFilename.replace('\\', '/');
        String filename = normalized.substring(normalized.lastIndexOf('/') + 1);
        if (filename.lastIndexOf('.') <= 0) {
            throw new IllegalArgumentException("The uploaded document must have a supported file extension.");
        }
        return filename;
    }

    public record ExtractedDocument(String text, String contentType) {
    }
}
