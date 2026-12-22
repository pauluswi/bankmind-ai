package com.bankmind.audit;

import java.time.Instant;

public record AuditEvent(
    String eventId,
    String userId,
    String eventType,
    Instant timestamp,
    String resourceId,
    String outcome,
    String correlationId
) {
}
