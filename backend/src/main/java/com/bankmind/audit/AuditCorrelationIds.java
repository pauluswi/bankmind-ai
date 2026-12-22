package com.bankmind.audit;

import java.util.UUID;

public final class AuditCorrelationIds {
    private AuditCorrelationIds() {
    }

    public static String fromRequest(String requestedId, String sessionId) {
        if (requestedId == null || requestedId.isBlank()) {
            return UUID.randomUUID().toString();
        }
        try {
            String normalizedId = UUID.fromString(requestedId).toString();
            if (sessionId != null && normalizedId.equalsIgnoreCase(sessionId)) {
                return UUID.randomUUID().toString();
            }
            return normalizedId;
        } catch (IllegalArgumentException exception) {
            return UUID.randomUUID().toString();
        }
    }
}
