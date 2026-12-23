package com.bankmind.quality;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record EvaluationReport(
    Instant evaluatedAt,
    String evaluationMode,
    int totalCases,
    Map<EvaluationCategory, Integer> casesByCategory,
    QualityMetrics metrics,
    List<EvaluationFailure> failedChecks,
    String metricNote
) {
    public EvaluationReport {
        casesByCategory = Map.copyOf(casesByCategory);
        failedChecks = List.copyOf(failedChecks);
    }

    public record QualityMetrics(
        double retrievalRecallAt5,
        double contextPrecisionAt5,
        double evidenceSupportRate,
        double answerRelevanceRate,
        double citationAccuracy,
        double abstentionAccuracy,
        double accessControlPassRate,
        double averageRetrievalLatencyMillis,
        double averageAnswerLatencyMillis
    ) {
    }

    public record EvaluationFailure(String caseId, EvaluationCategory category, String check) {
    }
}
