package com.bankmind.identity;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import com.bankmind.audit.InMemoryAuditRepository;
import com.bankmind.identity.AuthDtos.LoginResponse;
import com.bankmind.identity.AuthDtos.UserResponse;

@Service
public class MockAuthenticationService {
    private final InMemoryUserRepository users;
    private final InMemoryAuditRepository audit;
    private final Map<String, Employee> sessions = new ConcurrentHashMap<>();

    public MockAuthenticationService(InMemoryUserRepository users, InMemoryAuditRepository audit) {
        this.users = users;
        this.audit = audit;
    }

    public Optional<LoginResponse> login(String username, String password) {
        Optional<Employee> employee = users.findByUsername(username);
        if (employee.isEmpty() || !employee.get().password().equals(password)) {
            audit.loginFailed(username);
            return Optional.empty();
        }

        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, employee.get());
        Employee user = employee.get();
        audit.login(user.id(), UUID.randomUUID().toString());
        return Optional.of(new LoginResponse(
            sessionId,
            new UserResponse(user.id(), user.username(), user.displayName(), user.role(), user.department())
        ));
    }

    public Optional<UserResponse> getCurrentUser(String sessionId) {
        Employee user = sessions.get(sessionId);
        return Optional.ofNullable(user)
            .map(current -> new UserResponse(
                current.id(), current.username(), current.displayName(), current.role(), current.department()
            ));
    }

    public boolean logout(String sessionId) {
        Employee user = sessions.remove(sessionId);
        if (user == null) {
            return false;
        }
        audit.logout(user.id(), UUID.randomUUID().toString());
        return true;
    }
}
