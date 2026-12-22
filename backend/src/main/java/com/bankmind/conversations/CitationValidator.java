package com.bankmind.conversations;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.bankmind.ai.LlmResponse;
import com.bankmind.citations.Citation;
import com.bankmind.retrieval.RetrievedEvidence;

@Component
public class CitationValidator {
    public List<Citation> validate(LlmResponse response, List<RetrievedEvidence> evidence) {
        Map<String, RetrievedEvidence> evidenceByChunk = evidence.stream()
            .collect(Collectors.toMap(RetrievedEvidence::chunkId, Function.identity()));
        return response.citedChunkIds().stream()
            .distinct()
            .map(evidenceByChunk::get)
            .filter(java.util.Objects::nonNull)
            .map(item -> new Citation(
                item.chunkId(), item.documentId(), item.documentName(), item.documentVersion(),
                item.pageNumber(), item.sectionTitle(), excerpt(item.content())
            ))
            .toList();
    }

    private String excerpt(String content) {
        if (content.length() <= 280) {
            return content;
        }
        return content.substring(0, 277).stripTrailing() + "...";
    }
}
