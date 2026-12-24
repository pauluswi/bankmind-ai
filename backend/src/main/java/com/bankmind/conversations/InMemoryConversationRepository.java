package com.bankmind.conversations;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryConversationRepository {
    private final ConcurrentHashMap<String, Conversation> conversations = new ConcurrentHashMap<>();

    public Conversation create(String userId) {
        Instant now = Instant.now();
        Conversation conversation = new Conversation(
            UUID.randomUUID().toString(), userId, "New conversation", now, now, List.of()
        );
        conversations.put(conversation.conversationId(), conversation);
        return conversation;
    }

    public Optional<Conversation> findByIdForUser(String conversationId, String userId) {
        return Optional.ofNullable(conversations.get(conversationId))
            .filter(conversation -> conversation.userId().equals(userId));
    }

    public List<Conversation> findAllForUser(String userId) {
        return conversations.values().stream()
            .filter(conversation -> conversation.userId().equals(userId))
            .sorted(Comparator.comparing(Conversation::updatedAt).reversed())
            .toList();
    }

    public Conversation appendExchange(String conversationId, String userId, String question, ChatAnswer answer) {
        return conversations.compute(conversationId, (id, current) -> {
            if (current == null || !current.userId().equals(userId)) {
                throw new ConversationNotFoundException();
            }
            return current.append(question, answer);
        });
    }

    public void deleteForUser(String conversationId, String userId) {
        Conversation conversation = findByIdForUser(conversationId, userId)
            .orElseThrow(ConversationNotFoundException::new);
        conversations.remove(conversation.conversationId(), conversation);
    }

    public synchronized void clear() {
        conversations.clear();
    }

    public int count() {
        return conversations.size();
    }
}
