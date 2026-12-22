package com.bankmind.audit;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.bankmind.identity.AuthDtos.UserResponse;
import com.bankmind.identity.MockAuthenticationService;
import com.bankmind.identity.Role;

@RestController
@RequestMapping("/api/v1/admin/audit")
public class AdminAuditController {
    private final InMemoryAuditRepository audit;
    private final MockAuthenticationService authentication;

    public AdminAuditController(InMemoryAuditRepository audit, MockAuthenticationService authentication) {
        this.audit = audit;
        this.authentication = authentication;
    }

    @GetMapping
    public List<AuditEvent> list(
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        UserResponse user = requireUser(sessionId);
        if (user.role() != Role.ADMIN) {
            audit.accessDenied(user.id(), "ADMIN_AUDIT", UUID.randomUUID().toString());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator role is required.");
        }
        return audit.findAll();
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
