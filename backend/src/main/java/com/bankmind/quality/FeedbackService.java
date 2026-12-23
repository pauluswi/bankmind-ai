package com.bankmind.quality;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.bankmind.audit.AuditEvent;
import com.bankmind.audit.InMemoryAuditRepository;
import com.bankmind.conversations.ConversationMessageRole;
import com.bankmind.conversations.ConversationNotFoundException;
import com.bankmind.conversations.InMemoryConversationRepository;

@Service
public class FeedbackService {
    private final InMemoryConversationRepository conversations;
    private final InMemoryFeedbackRepository feedback;
    private final InMemoryAuditRepository audit;

    public FeedbackService(
        InMemoryConversationRepository conversations,
        InMemoryFeedbackRepository feedback,
        InMemoryAuditRepository audit
    ) {
        this.conversations = conversations;
        this.feedback = feedback;
        this.audit = audit;
    }

    public UserFeedback submit(
        String userId,
        String conversationId,
        String messageId,
        FeedbackCategory category,
        String comment
    ) {
        var conversation = conversations.findByIdForUser(conversationId, userId)
            .orElseThrow(ConversationNotFoundException::new);
        var message = conversation.messages().stream()
            .filter(candidate -> candidate.messageId().equals(messageId))
            .findFirst()
            .orElseThrow(ConversationNotFoundException::new);
        if (message.role() != ConversationMessageRole.ASSISTANT) {
            throw new IllegalArgumentException("Feedback can only be submitted for assistant responses.");
        }

        UserFeedback submitted = feedback.save(new UserFeedback(
            UUID.randomUUID().toString(), userId, conversationId, messageId, category,
            comment == null || comment.isBlank() ? null : comment.strip(), Instant.now()
        ));
        audit.record(new AuditEvent(
            UUID.randomUUID().toString(), userId, "USER_FEEDBACK", Instant.now(),
            messageId, category.name(), UUID.randomUUID().toString()
        ));
        return submitted;
    }
}
