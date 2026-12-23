package com.bankmind.quality;

import java.time.Instant;

public record UserFeedback(
    String feedbackId,
    String userId,
    String conversationId,
    String messageId,
    FeedbackCategory category,
    String comment,
    Instant submittedAt
) {
}
