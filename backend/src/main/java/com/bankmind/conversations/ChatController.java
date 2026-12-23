package com.bankmind.conversations;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.bankmind.conversations.ChatDtos.ChatRequest;
import com.bankmind.conversations.ChatDtos.ChatResponse;
import com.bankmind.conversations.ChatDtos.ConversationResponse;
import com.bankmind.conversations.ChatDtos.ConversationSummary;
import com.bankmind.audit.AuditCorrelationIds;
import com.bankmind.identity.AuthDtos.UserResponse;
import com.bankmind.identity.MockAuthenticationService;

@RestController
@RequestMapping("/api/v1")
public class ChatController {
    private final ChatService chat;
    private final MockAuthenticationService authentication;

    public ChatController(ChatService chat, MockAuthenticationService authentication) {
        this.chat = chat;
        this.authentication = authentication;
    }

    @PostMapping("/chat")
    public ChatResponse ask(
        @RequestBody @Valid ChatRequest request,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
        @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        UserResponse user = requireUser(sessionId);
        ChatService.ChatResult result = chat.ask(
            user.id(), user.role(), request.conversationId(), request.question(),
            correlationId(correlationId, sessionId)
        );
        ChatAnswer answer = result.answer();
        return new ChatResponse(
            result.conversationId(), result.messageId(), answer.answer(), answer.status(), answer.citations(),
            answer.provider(), answer.inputTokens(), answer.outputTokens()
        );
    }

    @PostMapping("/conversations")
    public ResponseEntity<ConversationResponse> createConversation(
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        UserResponse user = requireUser(sessionId);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ConversationResponse.from(chat.createConversation(user.id())));
    }

    @GetMapping("/conversations")
    public List<ConversationSummary> listConversations(
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        UserResponse user = requireUser(sessionId);
        return chat.listConversations(user.id()).stream().map(ConversationSummary::from).toList();
    }

    @GetMapping("/conversations/{conversationId}")
    public ConversationResponse getConversation(
        @PathVariable String conversationId,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        UserResponse user = requireUser(sessionId);
        return ConversationResponse.from(chat.getConversation(user.id(), conversationId));
    }

    @DeleteMapping("/conversations/{conversationId}")
    public ResponseEntity<Void> deleteConversation(
        @PathVariable String conversationId,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        UserResponse user = requireUser(sessionId);
        chat.deleteConversation(user.id(), conversationId);
        return ResponseEntity.noContent().build();
    }

    private UserResponse requireUser(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A valid demo session is required.");
        }
        return authentication.getCurrentUser(sessionId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "A valid demo session is required."
            ));
    }

    private String correlationId(String correlationId, String sessionId) {
        return AuditCorrelationIds.fromRequest(correlationId, sessionId);
    }
}
