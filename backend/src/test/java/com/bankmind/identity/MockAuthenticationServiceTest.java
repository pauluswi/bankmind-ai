package com.bankmind.identity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.bankmind.audit.InMemoryAuditRepository;

class MockAuthenticationServiceTest {
    private MockAuthenticationService authentication;
    private InMemoryAuditRepository audit;

    @BeforeEach
    void setUp() {
        audit = new InMemoryAuditRepository();
        authentication = new MockAuthenticationService(new InMemoryUserRepository(), audit);
    }

    @Test
    void acceptsPredefinedDemoCredentials() {
        var response = authentication.login("john.cs", "demo123");

        assertTrue(response.isPresent());
        assertEquals("john.cs", response.orElseThrow().user().username());
        assertEquals(Role.CUSTOMER_SERVICE, response.orElseThrow().user().role());
        assertNotEquals(response.orElseThrow().sessionId(), audit.findAll().getFirst().correlationId());
    }

    @Test
    void rejectsInvalidCredentials() {
        assertFalse(authentication.login("john.cs", "wrong").isPresent());
    }

    @Test
    void returnsOnlyCurrentSessionUser() {
        var login = authentication.login("david.comp", "demo123").orElseThrow();

        assertTrue(authentication.getCurrentUser(login.sessionId()).isPresent());
        authentication.logout(login.sessionId());
        assertFalse(authentication.getCurrentUser(login.sessionId()).isPresent());
        var logoutEvent = audit.findAll().getLast();
        assertEquals("USR-004", logoutEvent.userId());
        assertNotEquals(login.sessionId(), logoutEvent.correlationId());
    }

    @Test
    void doesNotAuditLogoutForAnInvalidSession() {
        assertFalse(authentication.logout("invalid-session"));
        assertTrue(audit.findAll().isEmpty());
    }
}
