package com.bankmind.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class AuditCorrelationIdsTest {
    @Test
    void replacesSessionTokensAndInvalidValuesWithServerGeneratedIds() {
        String sessionId = UUID.randomUUID().toString();

        String correlationId = AuditCorrelationIds.fromRequest(sessionId, sessionId);
        String normalizedSessionToken = AuditCorrelationIds.fromRequest(sessionId.toUpperCase(), sessionId);

        assertNotEquals(sessionId, correlationId);
        assertNotEquals(sessionId, normalizedSessionToken);
        assertTrue(AuditCorrelationIds.fromRequest("not-a-uuid", sessionId).matches(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
        ));
    }

    @Test
    void retainsValidNonSecretCorrelationIds() {
        String correlationId = UUID.randomUUID().toString();

        assertEquals(correlationId, AuditCorrelationIds.fromRequest(correlationId, "different-session"));
    }
}
