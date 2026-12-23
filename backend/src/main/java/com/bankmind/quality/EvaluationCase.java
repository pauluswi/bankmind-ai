package com.bankmind.quality;

import java.util.Set;

import com.bankmind.identity.Role;

public record EvaluationCase(
    String caseId,
    EvaluationCategory category,
    Role role,
    String question,
    Set<String> expectedDocumentIds,
    Set<String> forbiddenDocumentIds,
    Set<String> expectedAnswerTerms,
    boolean expectsAnswer
) {
    public EvaluationCase {
        expectedDocumentIds = Set.copyOf(expectedDocumentIds);
        forbiddenDocumentIds = Set.copyOf(forbiddenDocumentIds);
        expectedAnswerTerms = Set.copyOf(expectedAnswerTerms);
    }
}
