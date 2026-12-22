package com.bankmind.conversations;

import java.time.Instant;
import java.util.List;

public record Conversation(
    String conversationId,
    String userId,
    String title,
    Instant createdAt,
    Instant updatedAt,
    List<ConversationMessage> messages
) {
    public Conversation {
        messages = List.copyOf(messages);
    }

    public Conversation append(String question, ChatAnswer answer) {
        List<ConversationMessage> updatedMessages = new java.util.ArrayList<>(messages);
        updatedMessages.add(ConversationMessage.user(question));
        updatedMessages.add(ConversationMessage.assistant(answer));
        String updatedTitle = title.equals("New conversation")
            ? question.length() <= 72 ? question : question.substring(0, 69) + "..."
            : title;
        return new Conversation(
            conversationId, userId, updatedTitle, createdAt, Instant.now(), updatedMessages
        );
    }
}
