package com.bankmind.identity;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DocumentAccessPolicyTest {
    private final DocumentAccessPolicy policy = new DocumentAccessPolicy();

    @Test
    void enforcesCategoryPermissions() {
        assertTrue(policy.canRead(Role.CUSTOMER_SERVICE, DocumentCategory.KYC));
        assertFalse(policy.canRead(Role.CUSTOMER_SERVICE, DocumentCategory.LENDING));
        assertTrue(policy.canRead(Role.CREDIT_OFFICER, DocumentCategory.LENDING));
        assertTrue(policy.canRead(Role.ADMIN, DocumentCategory.IT_SECURITY));
    }
}
