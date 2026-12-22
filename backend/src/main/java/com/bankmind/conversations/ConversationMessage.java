package com.bankmind.conversations;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.bankmind.ai.ProviderMetadata;
import com.bankmind.citations.Citation;

public record ConversationMessage(
    String messageId,
    ConversationMessageRole role,
    String content,
    Instant createdAt,
    AnswerStatus answerStatus,
    List<Citation> citations,
    ProviderMetadata provider,
    int inputTokens,
    int outputTokens
) {
    public ConversationMessage {
        citations = List.copyOf(citations);
    }

    public static ConversationMessage user(String content) {
        return new ConversationMessage(
            UUID.randomUUID().toString(), ConversationMessageRole.USER, content,
            Instant.now(), null, List.of(), null, 0, 0
        );
    }

    public static ConversationMessage assistant(ChatAnswer answer) {
        return new ConversationMessage(
            UUID.randomUUID().toString(), ConversationMessageRole.ASSISTANT, answer.answer(),
            Instant.now(), answer.status(), answer.citations(), answer.provider(),
            answer.inputTokens(), answer.outputTokens()
        );
    }
}
