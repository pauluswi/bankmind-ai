package com.bankmind.audit;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.time.Instant;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryAuditRepository {
    private final List<AuditEvent> events = new CopyOnWriteArrayList<>();

    public void record(AuditEvent event) {
        events.add(event);
    }

    public AuditEvent login(String userId, String correlationId) {
        AuditEvent event = new AuditEvent(
            UUID.randomUUID().toString(),
            userId,
            "LOGIN",
            Instant.now(),
            null,
            "SUCCESS",
            correlationId
        );
        record(event);
        return event;
    }

    public AuditEvent loginFailed(String username) {
        AuditEvent event = new AuditEvent(
            UUID.randomUUID().toString(),
            null,
            "LOGIN",
            Instant.now(),
            username,
            "DENIED",
            UUID.randomUUID().toString()
        );
        record(event);
        return event;
    }

    public AuditEvent logout(String userId, String correlationId) {
        AuditEvent event = new AuditEvent(
            UUID.randomUUID().toString(),
            userId,
            "LOGOUT",
            Instant.now(),
            null,
            "SUCCESS",
            correlationId
        );
        record(event);
        return event;
    }

    public AuditEvent accessDenied(String userId, String resourceId, String correlationId) {
        AuditEvent event = new AuditEvent(
            UUID.randomUUID().toString(),
            userId,
            "ACCESS_DENIED",
            Instant.now(),
            resourceId,
            "DENIED",
            correlationId
        );
        record(event);
        return event;
    }

    public List<AuditEvent> findAll() {
        return List.copyOf(events);
    }

    public synchronized void clear() {
        events.clear();
    }

    public int count() {
        return events.size();
    }
}
