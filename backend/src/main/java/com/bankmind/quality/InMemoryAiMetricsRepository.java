package com.bankmind.quality;

import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAdder;

import org.springframework.stereotype.Repository;

import com.bankmind.conversations.AnswerStatus;
import com.bankmind.conversations.ChatAnswer;

@Repository
public class InMemoryAiMetricsRepository {
    private final LongAdder totalQuestions = new LongAdder();
    private final LongAdder answered = new LongAdder();
    private final LongAdder insufficientEvidence = new LongAdder();
    private final DoubleAdder responseTimeMillis = new DoubleAdder();
    private final LongAdder citations = new LongAdder();
    private final LongAdder inputTokens = new LongAdder();
    private final LongAdder outputTokens = new LongAdder();

    public void record(double elapsedMillis, ChatAnswer answer) {
        totalQuestions.increment();
        if (answer.status() == AnswerStatus.ANSWERED) {
            answered.increment();
        } else {
            insufficientEvidence.increment();
        }
        responseTimeMillis.add(Math.max(0, elapsedMillis));
        citations.add(answer.citations().size());
        inputTokens.add(answer.inputTokens());
        outputTokens.add(answer.outputTokens());
    }

    public Snapshot snapshot() {
        long count = totalQuestions.sum();
        return new Snapshot(
            count, answered.sum(), insufficientEvidence.sum(),
            count == 0 ? 0 : (double) responseTimeMillis.sum() / count,
            count == 0 ? 0 : (double) citations.sum() / count,
            inputTokens.sum(), outputTokens.sum()
        );
    }

    public synchronized void clear() {
        totalQuestions.reset();
        answered.reset();
        insufficientEvidence.reset();
        responseTimeMillis.reset();
        citations.reset();
        inputTokens.reset();
        outputTokens.reset();
    }

    public record Snapshot(
        long totalQuestions,
        long successfulResponses,
        long noAnswerResponses,
        double averageResponseLatencyMillis,
        double averageCitationCount,
        long estimatedInputTokens,
        long estimatedOutputTokens
    ) {
    }
}
