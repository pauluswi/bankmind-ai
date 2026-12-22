package com.bankmind.identity;

import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class DocumentAccessPolicy {
    private final Map<DocumentCategory, Set<Role>> allowedRoles = Map.of(
        DocumentCategory.KYC, Set.of(Role.CUSTOMER_SERVICE, Role.CREDIT_OFFICER, Role.COMPLIANCE_OFFICER, Role.ADMIN),
        DocumentCategory.LENDING, Set.of(Role.CREDIT_OFFICER, Role.COMPLIANCE_OFFICER, Role.ADMIN),
        DocumentCategory.COMPLIANCE, Set.of(Role.COMPLIANCE_OFFICER, Role.ADMIN),
        DocumentCategory.IT_SECURITY, Set.of(Role.IT_ADMIN, Role.ADMIN),
        DocumentCategory.OPERATIONS, Set.of(Role.CUSTOMER_SERVICE, Role.CREDIT_OFFICER, Role.COMPLIANCE_OFFICER, Role.IT_ADMIN, Role.ADMIN)
    );

    public boolean canRead(Role role, DocumentCategory category) {
        return role == Role.ADMIN || allowedRoles.getOrDefault(category, Set.of()).contains(role);
    }
}
