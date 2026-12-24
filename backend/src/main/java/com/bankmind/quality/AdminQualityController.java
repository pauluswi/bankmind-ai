package com.bankmind.quality;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.bankmind.audit.InMemoryAuditRepository;
import com.bankmind.audit.AuditEvent;
import com.bankmind.conversations.InMemoryConversationRepository;
import com.bankmind.documents.DocumentManagementService;
import com.bankmind.documents.InMemoryDocumentRepository;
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
    private final InMemoryDocumentRepository documents;
    private final InMemoryConversationRepository conversations;
    private final DocumentManagementService documentManagement;

    public AdminQualityController(
        QualityEvaluationService evaluation,
        InMemoryAiMetricsRepository metrics,
        InMemoryFeedbackRepository feedback,
        MockAuthenticationService authentication,
        InMemoryAuditRepository audit,
        InMemoryDocumentRepository documents,
        InMemoryConversationRepository conversations,
        DocumentManagementService documentManagement
    ) {
        this.evaluation = evaluation;
        this.metrics = metrics;
        this.feedback = feedback;
        this.authentication = authentication;
        this.audit = audit;
        this.documents = documents;
        this.conversations = conversations;
        this.documentManagement = documentManagement;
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

    @GetMapping("/dashboard")
    public Dashboard dashboard(
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        requireAdmin(sessionId, "ADMIN_DASHBOARD");
        long activeDocuments = documents.findAll().stream()
            .filter(document -> document.versions().stream()
                .anyMatch(version -> version.status() == com.bankmind.documents.DocumentStatus.ACTIVE))
            .count();
        return new Dashboard(
            documents.findAll().size(),
            (int) activeDocuments,
            conversations.count(),
            audit.count(),
            feedback.findAll().size(),
            metrics.snapshot(),
            true,
            "DEMO"
        );
    }

    @PostMapping("/demo/reset")
    public DashboardReset reset(
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        UserResponse user = requireAdminForReset(sessionId);
        conversations.clear();
        feedback.clear();
        metrics.clear();
        audit.clear();
        documents.clear();
        documentManagement.seedDemoDocuments();
        audit.record(new AuditEvent(
            UUID.randomUUID().toString(), user.id(), "DEMO_RESET", java.time.Instant.now(),
            "DEMO_DATA", "SUCCESS", UUID.randomUUID().toString()
        ));
        return new DashboardReset(
            true,
            "Demo documents, conversations, feedback, metrics, and audit history were reset.",
            java.time.Instant.now()
        );
    }

    private void requireAdmin(String sessionId, String resourceId) {
        UserResponse user = requireUser(sessionId);
        if (user.role() != Role.ADMIN) {
            audit.accessDenied(user.id(), resourceId, UUID.randomUUID().toString());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator role is required.");
        }
    }

    private UserResponse requireAdminForReset(String sessionId) {
        UserResponse user = requireUser(sessionId);
        if (user.role() != Role.ADMIN) {
            audit.accessDenied(user.id(), "ADMIN_DEMO_RESET", UUID.randomUUID().toString());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator role is required.");
        }
        return user;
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

    public record Dashboard(
        int documentCount,
        int activeDocumentCount,
        int conversationCount,
        int auditEventCount,
        int feedbackCount,
        Snapshot ai,
        boolean simulated,
        String environment
    ) {
    }

    public record DashboardReset(
        boolean reset,
        String message,
        java.time.Instant resetAt
    ) {
    }
}
