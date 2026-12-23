package com.bankmind.quality;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.bankmind.audit.InMemoryAuditRepository;
import com.bankmind.identity.AuthDtos.UserResponse;
import com.bankmind.identity.MockAuthenticationService;
import com.bankmind.identity.Role;
import com.bankmind.quality.InMemoryAiMetricsRepository.Snapshot;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminQualityController {
    private final QualityEvaluationService evaluation;
    private final InMemoryAiMetricsRepository metrics;
    private final InMemoryFeedbackRepository feedback;
    private final MockAuthenticationService authentication;
    private final InMemoryAuditRepository audit;

    public AdminQualityController(
        QualityEvaluationService evaluation,
        InMemoryAiMetricsRepository metrics,
        InMemoryFeedbackRepository feedback,
        MockAuthenticationService authentication,
        InMemoryAuditRepository audit
    ) {
        this.evaluation = evaluation;
        this.metrics = metrics;
        this.feedback = feedback;
        this.authentication = authentication;
        this.audit = audit;
    }

    @GetMapping("/evaluation")
    public EvaluationReport evaluate(
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        requireAdmin(sessionId, "ADMIN_EVALUATION");
        return evaluation.evaluate();
    }

    @GetMapping("/metrics")
    public AdminMetrics metrics(
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        requireAdmin(sessionId, "ADMIN_METRICS");
        EnumMap<FeedbackCategory, Long> feedbackCounts = feedback.findAll().stream()
            .collect(Collectors.groupingBy(
                UserFeedback::category, () -> new EnumMap<>(FeedbackCategory.class), Collectors.counting()
            ));
        return new AdminMetrics(
            metrics.snapshot(), feedback.findAll().size(), feedbackCounts, 0.0, true,
            "Mock-mode token counts and zero estimated provider cost are simulated; "
                + "latency and feedback totals are local in-memory observations."
        );
    }

    private void requireAdmin(String sessionId, String resourceId) {
        UserResponse user = requireUser(sessionId);
        if (user.role() != Role.ADMIN) {
            audit.accessDenied(user.id(), resourceId, UUID.randomUUID().toString());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator role is required.");
        }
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

    public record AdminMetrics(
        Snapshot ai,
        int feedbackCount,
        Map<FeedbackCategory, Long> feedbackByCategory,
        double estimatedProviderCost,
        boolean simulated,
        String note
    ) {
        public AdminMetrics {
            feedbackByCategory = Map.copyOf(feedbackByCategory);
        }
    }
}
