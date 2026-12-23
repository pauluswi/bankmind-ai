package com.bankmind.conversations;

import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.bankmind.ai.ProviderMetadata;
import com.bankmind.citations.Citation;

public final class ChatDtos {
    private ChatDtos() {
    }

    public record ChatRequest(
        String conversationId,
        @NotBlank @Size(max = 1200) String question
    ) {
    }

    public record ChatResponse(
        String conversationId,
        String messageId,
        String answer,
        AnswerStatus status,
        List<Citation> citations,
        ProviderMetadata provider,
        int inputTokens,
        int outputTokens
    ) {
    }

    public record ConversationSummary(
        String conversationId,
        String title,
        Instant createdAt,
        Instant updatedAt,
        int messageCount
    ) {
        static ConversationSummary from(Conversation conversation) {
            return new ConversationSummary(
                conversation.conversationId(), conversation.title(), conversation.createdAt(),
                conversation.updatedAt(), conversation.messages().size()
            );
        }
    }

    public record ConversationMessageResponse(
        String messageId,
        ConversationMessageRole role,
        String content,
        Instant createdAt,
        AnswerStatus status,
        List<Citation> citations,
        ProviderMetadata provider,
        int inputTokens,
        int outputTokens
    ) {
        static ConversationMessageResponse from(ConversationMessage message) {
            return new ConversationMessageResponse(
                message.messageId(), message.role(), message.content(), message.createdAt(),
                message.answerStatus(), message.citations(), message.provider(),
                message.inputTokens(), message.outputTokens()
            );
        }
    }

    public record ConversationResponse(
        String conversationId,
        String title,
        Instant createdAt,
        Instant updatedAt,
        List<ConversationMessageResponse> messages
    ) {
        static ConversationResponse from(Conversation conversation) {
            return new ConversationResponse(
                conversation.conversationId(), conversation.title(), conversation.createdAt(),
                conversation.updatedAt(),
                conversation.messages().stream().map(ConversationMessageResponse::from).toList()
            );
        }
    }
}
