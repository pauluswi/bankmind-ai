package com.bankmind.documents;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.bankmind.identity.Role;

@Component
public class DocumentChunker {
    private static final int MAX_CHUNK_CHARS = 900;
    private static final Pattern MARKDOWN_HEADING = Pattern.compile("^#{1,6}\\s+(.+)$");

    public List<IngestionChunk> chunk(
        String documentId,
        String text,
        DocumentClassification classification,
        Set<Role> allowedRoles
    ) {
        List<IngestionChunk> chunks = new ArrayList<>();
        String section = "Document";
        StringBuilder current = new StringBuilder();

        for (String line : text.split("\\n")) {
            var heading = MARKDOWN_HEADING.matcher(line.strip());
            if (heading.matches()) {
                addChunk(chunks, documentId, section, current, classification, allowedRoles);
                section = heading.group(1).strip();
                continue;
            }
            appendLine(chunks, documentId, section, current, line.strip(), classification, allowedRoles);
        }
        addChunk(chunks, documentId, section, current, classification, allowedRoles);
        return List.copyOf(chunks);
    }

    private void appendLine(
        List<IngestionChunk> chunks,
        String documentId,
        String section,
        StringBuilder current,
        String line,
        DocumentClassification classification,
        Set<Role> allowedRoles
    ) {
        if (line.isBlank()) {
            return;
        }
        for (String word : line.split("\\s+")) {
            int addedLength = word.length() + (current.isEmpty() ? 0 : 1);
            if (current.length() + addedLength > MAX_CHUNK_CHARS) {
                addChunk(chunks, documentId, section, current, classification, allowedRoles);
            }
            if (!current.isEmpty()) {
                current.append(' ');
            }
            current.append(word);
        }
    }

    private void addChunk(
        List<IngestionChunk> chunks,
        String documentId,
        String section,
        StringBuilder current,
        DocumentClassification classification,
        Set<Role> allowedRoles
    ) {
        if (current.isEmpty()) {
            return;
        }
        chunks.add(new IngestionChunk(
            UUID.randomUUID().toString(), documentId, "", chunks.size() + 1, null,
            section, classification, allowedRoles, current.toString()
        ));
        current.setLength(0);
    }
}
