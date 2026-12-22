package com.bankmind.identity;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryUserRepository {
    private final Map<String, Employee> users = new ConcurrentHashMap<>();

    public InMemoryUserRepository() {
        List<Employee> seedUsers = List.of(
            new Employee("USR-001", "admin", "Demo Administrator", "demo123", Role.ADMIN, "Operations"),
            new Employee("USR-002", "john.cs", "John Customer Service", "demo123", Role.CUSTOMER_SERVICE, "Customer Service"),
            new Employee("USR-003", "mary.credit", "Mary Credit Officer", "demo123", Role.CREDIT_OFFICER, "Lending"),
            new Employee("USR-004", "david.comp", "David Compliance Officer", "demo123", Role.COMPLIANCE_OFFICER, "Compliance"),
            new Employee("USR-005", "peter.it", "Peter IT Admin", "demo123", Role.IT_ADMIN, "IT Security")
        );
        seedUsers.forEach(user -> users.put(user.username(), user));
    }

    public Optional<Employee> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }
}
