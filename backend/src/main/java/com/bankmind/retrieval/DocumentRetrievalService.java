package com.bankmind.retrieval;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bankmind.ai.EmbeddingProvider;
import com.bankmind.documents.DocumentStatus;
import com.bankmind.documents.DocumentVersion;
import com.bankmind.documents.InMemoryDocumentRepository;
import com.bankmind.documents.IngestionChunk;
import com.bankmind.identity.DocumentAccessPolicy;
import com.bankmind.identity.Role;

@Service
public class DocumentRetrievalService {
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+");
    private static final Set<String> STOP_WORDS = Set.of(
        "a", "an", "and", "are", "as", "at", "be", "by", "do", "for", "from",
        "how", "i", "in", "is", "it", "of", "on", "or", "the", "to", "what",
        "when", "where", "which", "who", "with", "would", "can", "could", "should"
    );

    private final InMemoryDocumentRepository documents;
    private final DocumentAccessPolicy accessPolicy;
    private final EmbeddingProvider embeddings;
    private final RetrievalStrategy strategy;
    private final int topK;
    private final double minimumScore;

    public DocumentRetrievalService(
        InMemoryDocumentRepository documents,
        DocumentAccessPolicy accessPolicy,
        EmbeddingProvider embeddings,
        @Value("${bankmind.ai.retrieval.strategy:HYBRID}") String strategy,
        @Value("${bankmind.ai.retrieval.top-k:5}") int topK,
        @Value("${bankmind.ai.retrieval.minimum-score:0.08}") double minimumScore
    ) {
        this.documents = documents;
        this.accessPolicy = accessPolicy;
        this.embeddings = embeddings;
        try {
            this.strategy = RetrievalStrategy.valueOf(strategy.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unsupported retrieval strategy: " + strategy, exception);
        }
        if (topK < 1 || topK > 20) {
            throw new IllegalArgumentException("Retrieval top-K must be between 1 and 20.");
        }
        if (!Double.isFinite(minimumScore) || minimumScore < 0 || minimumScore > 1) {
            throw new IllegalArgumentException("Retrieval minimum score must be between 0 and 1.");
        }
        this.topK = topK;
        this.minimumScore = minimumScore;
    }

    public List<RetrievedEvidence> search(Role role, String query) {
        Set<String> queryTerms = terms(query);
        if (queryTerms.isEmpty()) {
            return List.of();
        }
        float[] queryVector = embeddings.generateEmbedding(query);
        List<ScoredEvidence> candidates = new ArrayList<>();

        for (var document : documents.findAll()) {
            if (!canAccess(role, document)) {
                continue;
            }
            for (DocumentVersion version : document.versions()) {
                if (!isCurrent(version, LocalDate.now())) {
                    continue;
                }
                for (IngestionChunk chunk : version.chunks()) {
                    if (!chunkAllowed(role, chunk)) {
                        continue;
                    }
                    double keywordScore = keywordScore(queryTerms, chunk.content());
                    double vectorScore = cosine(queryVector, embeddings.generateEmbedding(chunk.content()));
                    double score = switch (strategy) {
                        case KEYWORD -> keywordScore;
                        case VECTOR -> vectorScore;
                        case HYBRID -> (0.7 * keywordScore) + (0.3 * vectorScore);
                    };
                    if (score >= minimumScore) {
                        candidates.add(new ScoredEvidence(
                            new RetrievedEvidence(
                                chunk.chunkId(), document.documentId(), document.documentName(),
                                version.versionId(), version.version(), chunk.pageNumber(),
                                chunk.sectionTitle(), chunk.content(), score
                            ),
                            document.documentId(),
                            chunk.sequence()
                        ));
                    }
                }
            }
        }
        return candidates.stream()
            .sorted(Comparator.comparingDouble((ScoredEvidence item) -> item.evidence().score()).reversed()
                .thenComparing(ScoredEvidence::documentId)
                .thenComparingInt(ScoredEvidence::sequence))
            .limit(topK)
            .map(ScoredEvidence::evidence)
            .toList();
    }

    private boolean canAccess(Role role, com.bankmind.documents.KnowledgeDocument document) {
        return role == Role.ADMIN || (document.allowedRoles().contains(role)
            && accessPolicy.canRead(role, document.category()));
    }

    private boolean chunkAllowed(Role role, IngestionChunk chunk) {
        return role == Role.ADMIN || chunk.allowedRoles().contains(role);
    }

    private boolean isCurrent(DocumentVersion version, LocalDate today) {
        return version.status() == DocumentStatus.ACTIVE
            && !version.effectiveDate().isAfter(today)
            && (version.expiryDate() == null || !version.expiryDate().isBefore(today));
    }

    private double keywordScore(Set<String> queryTerms, String content) {
        if (queryTerms.isEmpty()) {
            return 0;
        }
        Set<String> contentTerms = terms(content);
        long matchingTerms = queryTerms.stream().filter(contentTerms::contains).count();
        return (double) matchingTerms / queryTerms.size();
    }

    private Set<String> terms(String text) {
        Set<String> result = new HashSet<>();
        Matcher matcher = WORD.matcher(text.toLowerCase(Locale.ROOT));
        while (matcher.find()) {
            String word = matcher.group();
            if (word.length() > 2 && !STOP_WORDS.contains(word)) {
                result.add(word);
            }
        }
        return result;
    }

    private double cosine(float[] left, float[] right) {
        if (left.length != embeddings.getDimensions() || right.length != embeddings.getDimensions()) {
            throw new IllegalStateException("Embedding dimensions do not match the configured provider.");
        }
        double dotProduct = 0;
        for (int index = 0; index < left.length; index++) {
            dotProduct += left[index] * right[index];
        }
        return Math.max(0, dotProduct);
    }

    private record ScoredEvidence(RetrievedEvidence evidence, String documentId, int sequence) {
    }
}
