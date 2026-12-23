package com.bankmind.conversations;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.bankmind.audit.AuditEvent;
import com.bankmind.audit.InMemoryAuditRepository;
import com.bankmind.identity.Role;
import com.bankmind.quality.InMemoryAiMetricsRepository;

@Service
public class ChatService {
    private final InMemoryConversationRepository conversations;
    private final RagOrchestrator rag;
    private final InMemoryAuditRepository audit;
    private final InMemoryAiMetricsRepository metrics;

    public ChatService(
        InMemoryConversationRepository conversations,
        RagOrchestrator rag,
        InMemoryAuditRepository audit,
        InMemoryAiMetricsRepository metrics
    ) {
        this.conversations = conversations;
        this.rag = rag;
        this.audit = audit;
        this.metrics = metrics;
    }

    public Conversation createConversation(String userId) {
        return conversations.create(userId);
    }

    public List<Conversation> listConversations(String userId) {
        return conversations.findAllForUser(userId);
    }

    public Conversation getConversation(String userId, String conversationId) {
        return conversations.findByIdForUser(conversationId, userId)
            .orElseThrow(ConversationNotFoundException::new);
    }

    public void deleteConversation(String userId, String conversationId) {
        conversations.deleteForUser(conversationId, userId);
    }

    public ChatResult ask(
        String userId,
        Role role,
        String conversationId,
        String question,
        String correlationId
    ) {
        Conversation conversation = conversationId == null || conversationId.isBlank()
            ? conversations.create(userId)
            : getConversation(userId, conversationId);
        String context = conversation.messages().stream()
            .filter(message -> message.role() == ConversationMessageRole.USER)
            .skip(Math.max(0, conversation.messages().size() / 2L - 4))
            .map(ConversationMessage::content)
            .collect(java.util.stream.Collectors.joining("\n"));

        recordAudit(userId, "QUESTION_SUBMISSION", conversation.conversationId(), "SUCCESS", correlationId);
        long startedAt = System.nanoTime();
        ChatAnswer answer = rag.answer(role, question, context);
        double responseTimeMillis = (System.nanoTime() - startedAt) / 1_000_000.0;
        recordAudit(
            userId, "DOCUMENT_RETRIEVAL", conversation.conversationId(),
            answer.status() == AnswerStatus.ANSWERED ? "SUCCESS" : "NO_EVIDENCE", correlationId
        );
        Conversation updatedConversation = conversations.appendExchange(
            conversation.conversationId(), userId, question, answer
        );
        ConversationMessage responseMessage = updatedConversation.messages()
            .get(updatedConversation.messages().size() - 1);
        metrics.record(responseTimeMillis, answer);
        recordAudit(
            userId, "AI_RESPONSE_GENERATION", conversation.conversationId(), answer.status().name(), correlationId
        );
        return new ChatResult(conversation.conversationId(), responseMessage.messageId(), answer);
    }

    private void recordAudit(
        String userId,
        String type,
        String resourceId,
        String outcome,
        String correlationId
    ) {
        audit.record(new AuditEvent(
            UUID.randomUUID().toString(), userId, type, Instant.now(), resourceId, outcome, correlationId
        ));
    }

    public record ChatResult(String conversationId, String messageId, ChatAnswer answer) {
    }
}
