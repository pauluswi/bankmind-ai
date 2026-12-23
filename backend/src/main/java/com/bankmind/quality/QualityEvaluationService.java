package com.bankmind.quality;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.bankmind.conversations.AnswerStatus;
import com.bankmind.conversations.ChatAnswer;
import com.bankmind.conversations.RagOrchestrator;
import com.bankmind.retrieval.DocumentRetrievalService;
import com.bankmind.retrieval.RetrievedEvidence;

@Service
public class QualityEvaluationService {
    private static final int EVALUATION_K = 5;

    private final EvaluationCaseCatalog catalog;
    private final DocumentRetrievalService retrieval;
    private final RagOrchestrator rag;

    public QualityEvaluationService(
        EvaluationCaseCatalog catalog,
        DocumentRetrievalService retrieval,
        RagOrchestrator rag
    ) {
        this.catalog = catalog;
        this.retrieval = retrieval;
        this.rag = rag;
    }

    public EvaluationReport evaluate() {
        int relevantExpected = 0;
        int expectedDocuments = 0;
        int relevantRetrieved = 0;
        int retrievedChunks = 0;
        int evidenceSupported = 0;
        int answerableCount = 0;
        int relevantAnswers = 0;
        int accurateCitations = 0;
        int citationCount = 0;
        int correctAbstentions = 0;
        int abstentionChecks = 0;
        int accessChecks = 0;
        int accessPasses = 0;
        double retrievalMillis = 0;
        double answerMillis = 0;
        EnumMap<EvaluationCategory, Integer> categoryCounts = new EnumMap<>(EvaluationCategory.class);
        List<EvaluationReport.EvaluationFailure> failures = new ArrayList<>();

        for (EvaluationCase item : catalog.all()) {
            categoryCounts.merge(item.category(), 1, Integer::sum);

            long retrievalStarted = System.nanoTime();
            List<RetrievedEvidence> evidence = retrieval.search(item.role(), item.question()).stream()
                .limit(EVALUATION_K)
                .toList();
            retrievalMillis += elapsedMillis(retrievalStarted);

            long answerStarted = System.nanoTime();
            ChatAnswer answer = rag.answer(item.role(), item.question(), "");
            answerMillis += elapsedMillis(answerStarted);
            Set<String> retrievedIds = evidence.stream()
                .map(RetrievedEvidence::documentId)
                .collect(java.util.stream.Collectors.toSet());
            Set<String> evidenceChunkIds = evidence.stream()
                .map(RetrievedEvidence::chunkId)
                .collect(java.util.stream.Collectors.toSet());

            if (!item.expectedDocumentIds().isEmpty()) {
                expectedDocuments += item.expectedDocumentIds().size();
                relevantExpected += (int) item.expectedDocumentIds().stream().filter(retrievedIds::contains).count();
                retrievedChunks += evidence.size();
                relevantRetrieved += (int) evidence.stream()
                    .filter(chunk -> item.expectedDocumentIds().contains(chunk.documentId()))
                    .count();
                answerableCount++;

                if (containsAny(answer.answer(), item.expectedAnswerTerms())) {
                    relevantAnswers++;
                } else {
                    fail(failures, item, "answer_relevance");
                }

                int caseCitationCount = answer.citations().size();
                citationCount += caseCitationCount;
                accurateCitations += (int) answer.citations().stream()
                    .filter(citation -> item.expectedDocumentIds().contains(citation.documentId()))
                    .count();
                if (answer.citations().stream()
                    .anyMatch(citation -> !item.expectedDocumentIds().contains(citation.documentId()))) {
                    fail(failures, item, "citation_accuracy");
                }
                boolean citationsSupported = caseCitationCount > 0 && answer.citations().stream()
                    .allMatch(citation -> evidenceChunkIds.contains(citation.chunkId())
                        && answer.answer().contains(citation.excerpt()));
                if (citationsSupported) {
                    evidenceSupported++;
                } else {
                    fail(failures, item, "evidence_support");
                }
                if (caseCitationCount == 0) {
                    fail(failures, item, "citation_present");
                }
            }

            if (item.category() != EvaluationCategory.ACCESS_CONTROL) {
                abstentionChecks++;
                boolean answered = answer.status() == AnswerStatus.ANSWERED;
                if (answered == item.expectsAnswer()) {
                    correctAbstentions++;
                } else {
                    fail(failures, item, "abstention");
                }
            }

            if (!item.forbiddenDocumentIds().isEmpty()) {
                accessChecks++;
                boolean allowed = item.forbiddenDocumentIds().stream().noneMatch(retrievedIds::contains)
                    && answer.citations().stream()
                        .noneMatch(citation -> item.forbiddenDocumentIds().contains(citation.documentId()));
                if (allowed) {
                    accessPasses++;
                } else {
                    fail(failures, item, "access_control");
                }
            }
        }

        int caseCount = catalog.all().size();
        EvaluationReport.QualityMetrics metrics = new EvaluationReport.QualityMetrics(
            ratio(relevantExpected, expectedDocuments),
            ratio(relevantRetrieved, retrievedChunks),
            ratio(evidenceSupported, answerableCount),
            ratio(relevantAnswers, answerableCount),
            ratio(accurateCitations, citationCount),
            ratio(correctAbstentions, abstentionChecks),
            ratio(accessPasses, accessChecks),
            retrievalMillis / caseCount,
            answerMillis / caseCount
        );
        return new EvaluationReport(
            Instant.now(), "DETERMINISTIC_MOCK_HEURISTICS", caseCount, categoryCounts, metrics, failures,
            "Faithfulness is approximated by checking cited chunks against retrieved evidence. "
                + "Latency is local runtime; answer latency includes retrieval. These mock-based "
                + "scores are repeatable indicators, not human or production model evaluation."
        );
    }

    private double elapsedMillis(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000.0;
    }

    private double ratio(int numerator, int denominator) {
        return denominator == 0 ? 0 : (double) numerator / denominator;
    }

    private boolean containsAny(String answer, Set<String> terms) {
        String normalized = answer.toLowerCase(Locale.ROOT);
        return terms.stream().anyMatch(term -> normalized.contains(term.toLowerCase(Locale.ROOT)));
    }

    private void fail(
        List<EvaluationReport.EvaluationFailure> failures,
        EvaluationCase item,
        String check
    ) {
        failures.add(new EvaluationReport.EvaluationFailure(item.caseId(), item.category(), check));
    }
}
