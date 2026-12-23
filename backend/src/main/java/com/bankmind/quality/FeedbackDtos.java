package com.bankmind.quality;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class FeedbackDtos {
    private FeedbackDtos() {
    }

    public record FeedbackRequest(
        @NotBlank String conversationId,
        @NotBlank String messageId,
        @NotNull FeedbackCategory category,
        @Size(max = 500) String comment
    ) {
    }

    public record FeedbackResponse(
        String feedbackId,
        String conversationId,
        String messageId,
        FeedbackCategory category,
        Instant submittedAt
    ) {
        static FeedbackResponse from(UserFeedback feedback) {
            return new FeedbackResponse(
                feedback.feedbackId(), feedback.conversationId(), feedback.messageId(),
                feedback.category(), feedback.submittedAt()
            );
        }
    }
}
