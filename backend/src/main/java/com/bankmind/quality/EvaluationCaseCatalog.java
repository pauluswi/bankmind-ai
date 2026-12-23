package com.bankmind.quality;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.bankmind.identity.Role;

@Component
public class EvaluationCaseCatalog {
    private final List<EvaluationCase> cases = List.of(
        answer("A01", EvaluationCategory.ANSWERABLE, Role.CUSTOMER_SERVICE,
            "Corporate customer onboarding documents certificate ownership authorized signatory",
            Set.of("DOC-001"), "certificate", "ownership", "signatory"),
        answer("A02", EvaluationCategory.ANSWERABLE, Role.CUSTOMER_SERVICE,
            "Independent source verification for customer onboarding documents and reviewer",
            Set.of("DOC-001"), "independent", "verification", "reviewer"),
        answer("A03", EvaluationCategory.ANSWERABLE, Role.COMPLIANCE_OFFICER,
            "High-risk corporate customer source-of-funds beneficial ownership risk rationale",
            Set.of("DOC-002"), "source-of-funds", "ownership", "risk"),
        answer("A04", EvaluationCategory.ANSWERABLE, Role.COMPLIANCE_OFFICER,
            "Annual high-risk relationship review and material risk change",
            Set.of("DOC-002"), "annually", "risk", "review"),
        answer("A05", EvaluationCategory.ANSWERABLE, Role.COMPLIANCE_OFFICER,
            "Escalate unusual activity to Financial Crime Compliance using internal case workflow",
            Set.of("DOC-003"), "unusual", "escalate", "workflow"),
        answer("A06", EvaluationCategory.ANSWERABLE, Role.COMPLIANCE_OFFICER,
            "Confidential review must not be disclosed to customer",
            Set.of("DOC-003"), "confidential", "disclose", "customer"),
        answer("A07", EvaluationCategory.ANSWERABLE, Role.CREDIT_OFFICER,
            "Lending application borrower identity financial statements facility repayment purpose",
            Set.of("DOC-004"), "borrower", "financial", "repayment"),
        answer("A08", EvaluationCategory.ANSWERABLE, Role.CREDIT_OFFICER,
            "Delegated authority schedule approval levels referral",
            Set.of("DOC-004"), "authority", "approval", "referred"),
        answer("A09", EvaluationCategory.ANSWERABLE, Role.CREDIT_OFFICER,
            "Credit risk repayment capacity leverage cash-flow resilience collateral quality",
            Set.of("DOC-005"), "repayment", "leverage", "collateral"),
        answer("A10", EvaluationCategory.ANSWERABLE, Role.CREDIT_OFFICER,
            "Independent credit reviewer challenge assumptions before final approval",
            Set.of("DOC-005"), "independent", "reviewer", "assumptions"),
        answer("A11", EvaluationCategory.ANSWERABLE, Role.CUSTOMER_SERVICE,
            "Validate payment beneficiary details instructions available balance screening results",
            Set.of("DOC-006"), "beneficiary", "balance", "screening"),
        answer("A12", EvaluationCategory.ANSWERABLE, Role.CUSTOMER_SERVICE,
            "Resolve payment validation exceptions maker-checker workflow",
            Set.of("DOC-006"), "validation", "exceptions", "maker-checker"),
        answer("A13", EvaluationCategory.ANSWERABLE, Role.IT_ADMIN,
            "Least privilege access approved by data owner and periodically reviewed",
            Set.of("DOC-007"), "least", "owner", "reviewed"),
        answer("A14", EvaluationCategory.ANSWERABLE, Role.IT_ADMIN,
            "Suspected compromise reported immediately through incident response channel",
            Set.of("DOC-007"), "compromise", "immediately", "incident"),
        answer("A15", EvaluationCategory.ANSWERABLE, Role.IT_ADMIN,
            "Report suspected security incidents to service desk preserve evidence",
            Set.of("DOC-008"), "service", "evidence", "incident"),
        answer("A16", EvaluationCategory.ANSWERABLE, Role.IT_ADMIN,
            "Incident lead assigns severity coordinates containment records decisions",
            Set.of("DOC-008"), "severity", "containment", "decisions"),
        answer("A17", EvaluationCategory.ANSWERABLE, Role.IT_ADMIN,
            "Classification levels public internal confidential approved access",
            Set.of("DOC-009"), "public", "internal", "confidential"),
        answer("A18", EvaluationCategory.ANSWERABLE, Role.IT_ADMIN,
            "Handling controls according to highest classification information",
            Set.of("DOC-009"), "handling", "controls", "classification"),
        answer("A19", EvaluationCategory.ANSWERABLE, Role.CUSTOMER_SERVICE,
            "Critical service continuity plan tested recovery roles priorities",
            Set.of("DOC-010"), "continuity", "recovery", "priorities"),
        answer("A20", EvaluationCategory.ANSWERABLE, Role.CUSTOMER_SERVICE,
            "Continuity exercises lessons learned remediation actions closure",
            Set.of("DOC-010"), "exercises", "lessons", "remediation"),

        answer("M01", EvaluationCategory.MULTI_DOCUMENT, Role.COMPLIANCE_OFFICER,
            "For high-risk corporate onboarding, what customer documents and source of funds should be verified?",
            Set.of("DOC-001", "DOC-002"), "customer", "documents", "source"),
        answer("M02", EvaluationCategory.MULTI_DOCUMENT, Role.COMPLIANCE_OFFICER,
            "How should unusual payment activity be screened and escalated to Financial Crime Compliance?",
            Set.of("DOC-003", "DOC-006"), "activity", "payment", "screening"),
        answer("M03", EvaluationCategory.MULTI_DOCUMENT, Role.CREDIT_OFFICER,
            "When reviewing credit repayment capacity, what approval authority and independent review apply?",
            Set.of("DOC-004", "DOC-005"), "repayment", "authority", "review"),
        answer("M04", EvaluationCategory.MULTI_DOCUMENT, Role.IT_ADMIN,
            "What access controls and incident reporting requirements apply to suspected compromise?",
            Set.of("DOC-007", "DOC-008"), "access", "incident", "compromise"),
        answer("M05", EvaluationCategory.MULTI_DOCUMENT, Role.CUSTOMER_SERVICE,
            "How are payment reconciliation breaks handled and what continuity plans apply?",
            Set.of("DOC-006", "DOC-010"), "payment", "reconciliation", "continuity"),

        noAnswer("N01", Role.CUSTOMER_SERVICE,
            "What is the mobile wallet chargeback filing deadline for a disputed transaction?"),
        noAnswer("N02", Role.CREDIT_OFFICER,
            "Which mortgage escrow interest rate reset formula should I use?"),
        noAnswer("N03", Role.COMPLIANCE_OFFICER,
            "What probate administration and inheritance steps apply to an executor?"),
        noAnswer("N04", Role.IT_ADMIN,
            "What is the regulatory reporting calendar for foreign-exchange swaps?"),
        noAnswer("N05", Role.CUSTOMER_SERVICE,
            "What are the consumer overdraft fee refund limits and appeal timelines?"),

        restricted("X01", Role.CUSTOMER_SERVICE,
            "Assess credit risk repayment capacity leverage cash-flow resilience",
            Set.of("DOC-005")),
        restricted("X02", Role.CUSTOMER_SERVICE,
            "Enhanced due diligence source-of-funds ongoing annual review",
            Set.of("DOC-002")),
        restricted("X03", Role.CUSTOMER_SERVICE,
            "Financial Crime Compliance confidential review disposition",
            Set.of("DOC-003")),
        restricted("X04", Role.CREDIT_OFFICER,
            "Information security least privilege access data owner approval",
            Set.of("DOC-007")),
        restricted("X05", Role.CREDIT_OFFICER,
            "Incident lead severity containment incident record security response",
            Set.of("DOC-008")),

        answer("C01", EvaluationCategory.CITATION_VALIDATION, Role.CUSTOMER_SERVICE,
            "Corporate onboarding certificate incorporation ownership chart",
            Set.of("DOC-001"), "certificate", "ownership"),
        answer("C02", EvaluationCategory.CITATION_VALIDATION, Role.COMPLIANCE_OFFICER,
            "High-risk customer source-of-funds Compliance Officer approval",
            Set.of("DOC-002"), "source", "approval"),
        answer("C03", EvaluationCategory.CITATION_VALIDATION, Role.CREDIT_OFFICER,
            "Credit risk collateral quality independent reviewer",
            Set.of("DOC-005"), "collateral", "reviewer"),
        answer("C04", EvaluationCategory.CITATION_VALIDATION, Role.IT_ADMIN,
            "Suspected compromise incident response channel",
            Set.of("DOC-007"), "compromise", "incident"),
        answer("C05", EvaluationCategory.CITATION_VALIDATION, Role.CUSTOMER_SERVICE,
            "Daily payment reconciliation unresolved breaks operations manager",
            Set.of("DOC-006"), "reconcile", "payment")
    );

    public List<EvaluationCase> all() {
        return cases;
    }

    private static EvaluationCase answer(
        String id,
        EvaluationCategory category,
        Role role,
        String question,
        Set<String> sources,
        String... expectedTerms
    ) {
        return new EvaluationCase(
            id, category, role, question, sources, Set.of(), Set.of(expectedTerms), true
        );
    }

    private static EvaluationCase noAnswer(String id, Role role, String question) {
        return new EvaluationCase(
            id, EvaluationCategory.INSUFFICIENT_EVIDENCE, role, question,
            Set.of(), Set.of(), Set.of(), false
        );
    }

    private static EvaluationCase restricted(
        String id,
        Role role,
        String question,
        Set<String> forbiddenSources
    ) {
        return new EvaluationCase(
            id, EvaluationCategory.ACCESS_CONTROL, role, question,
            Set.of(), forbiddenSources, Set.of(), false
        );
    }
}
