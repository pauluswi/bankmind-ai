package com.bankmind.conversations;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.bankmind.audit.AuditEvent;
import com.bankmind.audit.InMemoryAuditRepository;
import com.bankmind.identity.Role;

@Service
public class ChatService {
    private final InMemoryConversationRepository conversations;
    private final RagOrchestrator rag;
    private final InMemoryAuditRepository audit;

    public ChatService(
        InMemoryConversationRepository conversations,
        RagOrchestrator rag,
        InMemoryAuditRepository audit
    ) {
        this.conversations = conversations;
        this.rag = rag;
        this.audit = audit;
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
        ChatAnswer answer = rag.answer(role, question, context);
        recordAudit(
            userId, "DOCUMENT_RETRIEVAL", conversation.conversationId(),
            answer.status() == AnswerStatus.ANSWERED ? "SUCCESS" : "NO_EVIDENCE", correlationId
        );
        conversations.appendExchange(conversation.conversationId(), userId, question, answer);
        recordAudit(
            userId, "AI_RESPONSE_GENERATION", conversation.conversationId(), answer.status().name(), correlationId
        );
        return new ChatResult(conversation.conversationId(), answer);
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

    public record ChatResult(String conversationId, ChatAnswer answer) {
    }
}
