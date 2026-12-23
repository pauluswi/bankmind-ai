package com.bankmind.quality;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.bankmind.identity.AuthDtos.UserResponse;
import com.bankmind.identity.MockAuthenticationService;
import com.bankmind.quality.FeedbackDtos.FeedbackRequest;
import com.bankmind.quality.FeedbackDtos.FeedbackResponse;

@RestController
@RequestMapping("/api/v1/feedback")
public class FeedbackController {
    private final FeedbackService feedback;
    private final MockAuthenticationService authentication;

    public FeedbackController(FeedbackService feedback, MockAuthenticationService authentication) {
        this.feedback = feedback;
        this.authentication = authentication;
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> submit(
        @RequestBody @Valid FeedbackRequest request,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        UserResponse user = requireUser(sessionId);
        UserFeedback submitted = feedback.submit(
            user.id(), request.conversationId(), request.messageId(), request.category(), request.comment()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(FeedbackResponse.from(submitted));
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
}
