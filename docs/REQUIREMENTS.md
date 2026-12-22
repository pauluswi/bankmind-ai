# BankMind AI
## REQUIREMENTS.md

**Project:** BankMind AI – Enterprise Banking Knowledge Intelligence Platform  
**Document Type:** Product & Technical Requirements  
**Version:** 1.0  
**Status:** Initial Development Specification  
**Project Type:** AI Solution Architecture Showcase  
**Implementation Strategy:** Demo-first, mock-heavy, locally executable

---

# 1. Project Overview

## 1.1 Purpose

BankMind AI is a demonstration of an enterprise-grade Banking Knowledge Intelligence Platform powered by Retrieval-Augmented Generation (RAG).

The application allows bank employees to ask natural-language questions about internal banking policies, procedures, operational guidelines and technical documentation.

The system retrieves relevant information from a simulated banking document repository and generates contextual answers using an LLM.

Every generated answer should provide supporting document references to demonstrate traceability and reduce unsupported responses.

The project demonstrates how AI can be integrated into enterprise banking environments while addressing:

- Information security.
- Role-based document access.
- Document versioning.
- Knowledge retrieval.
- AI response quality.
- Auditability.
- AI governance.

## 1.2 Primary Objective

Demonstrate the architecture, design and implementation capabilities of an Enterprise AI Solution Architect.

The project should demonstrate:

1. Enterprise RAG architecture.
2. LLM integration and abstraction.
3. Document ingestion and knowledge retrieval.
4. Permission-aware retrieval.
5. Source citation and answer traceability.
6. AI evaluation and hallucination mitigation.
7. Enterprise security architecture.
8. AI observability and cost monitoring.

## 1.3 Demo-First Philosophy

This project prioritizes architectural demonstration over infrastructure complexity.

The implementation MUST use mocks wherever a realistic enterprise integration is not essential to demonstrate the architecture.

The following principles apply:

- No Docker or container dependency.
- No Kubernetes.
- No real banking integration.
- No production identity provider requirement.
- No real customer data.
- No complex distributed microservices.
- No mandatory cloud deployment.
- No paid infrastructure requirement.
- Application must run locally on a developer workstation.

The architecture should nevertheless remain extensible toward enterprise production deployment.

---

# 2. Scope

## 2.1 In Scope

- Employee AI Chat Portal.
- Admin Document Management Portal.
- Mock banking employee authentication.
- Mock role-based access control.
- Mock banking policy documents.
- Document upload and processing.
- Document chunking and metadata extraction.
- Embedding generation.
- Vector-based retrieval.
- Hybrid search.
- LLM integration.
- Source citations.
- Document version management.
- AI response evaluation.
- Audit logging.
- AI usage and cost monitoring.
- Demo scenarios and test datasets.

## 2.2 Out of Scope

The following are explicitly excluded from the initial implementation:

- Production banking deployment.
- Real customer information.
- Core banking integration.
- Real-time payment integration.
- Actual credit decision processing.
- Actual AML transaction monitoring.
- Enterprise SSO integration.
- Production-grade high availability.
- Distributed infrastructure.
- Kubernetes orchestration.
- Production disaster recovery.
- Real regulatory reporting.

---

# 3. Target Users

## 3.1 Bank Employee

Uses the AI assistant to retrieve information from approved banking documents.

Responsibilities:

- Ask questions.
- Review AI-generated answers.
- Inspect supporting references.
- Provide answer feedback.
- Review conversation history.

## 3.2 Compliance Officer

Uses the system to retrieve compliance and regulatory procedures.

Additional capabilities:

- Access compliance documents.
- Review source references.
- Search applicable policies.
- Identify potentially conflicting policies.

## 3.3 Credit Officer

Uses the system to retrieve lending policies and credit procedures.

Additional capabilities:

- Access lending documentation.
- Retrieve credit risk procedures.
- Search loan origination policies.

## 3.4 System Administrator

Manages the simulated knowledge repository.

Responsibilities:

- Upload documents.
- Manage document metadata.
- Manage document versions.
- Assign document access permissions.
- Monitor ingestion status.
- Review system activity.

---

# 4. Functional Requirements

## FR-001: User Authentication

The application MUST provide a simulated employee authentication mechanism.

Implementation:

- Predefined employee accounts.
- Mock password authentication.
- Mock JWT or session-based authentication.
- Role assignment.
- User logout.

No external identity provider is required.

### Mock Users

| Username | Password | Role |
|---|---|---|
| admin | demo123 | ADMIN |
| john.cs | demo123 | CUSTOMER_SERVICE |
| mary.credit | demo123 | CREDIT_OFFICER |
| david.comp | demo123 | COMPLIANCE_OFFICER |
| peter.it | demo123 | IT_ADMIN |

Passwords are demonstration credentials only.

The application MUST NOT use these credentials in a production environment.

---

## FR-002: Role-Based Access Control

The system MUST simulate role-based access to banking documents.

### Document Permission Matrix

| Role | KYC | Lending | Compliance | IT Security |
|---|---|---|---|---|
| CUSTOMER_SERVICE | READ | NONE | NONE | NONE |
| CREDIT_OFFICER | READ | READ | NONE | NONE |
| COMPLIANCE_OFFICER | READ | READ | READ | NONE |
| IT_ADMIN | NONE | NONE | NONE | READ |
| ADMIN | ALL | ALL | ALL | ALL |

Requirements:

- Access permissions MUST be checked before document retrieval.
- Unauthorized documents MUST NOT enter the LLM context.
- Search results MUST respect user permissions.
- Document metadata visibility MUST follow configured access rules.
- Access violations MUST be recorded in audit logs.

For demonstration purposes, the access-control engine may use predefined mock policies.

---

## FR-003: Document Management

The administrator MUST be able to manage the knowledge repository.

Supported document types:

- PDF
- DOCX
- TXT
- Markdown

Required functionality:

1. Upload document.
2. View document list.
3. View document metadata.
4. Assign document category.
5. Assign classification.
6. Assign document owner.
7. Configure access roles.
8. Activate or deactivate documents.
9. Upload new document versions.
10. View document processing status.

### Document Metadata

Each document MUST contain:

| Field | Description |
|---|---|
| documentId | Unique identifier |
| documentName | Original filename |
| category | KYC, Lending, Compliance, IT Security |
| version | Document version |
| owner | Department owner |
| classification | PUBLIC, INTERNAL, CONFIDENTIAL |
| effectiveDate | Effective date |
| expiryDate | Optional expiry date |
| status | ACTIVE, DRAFT, SUPERSEDED |
| allowedRoles | Authorized employee roles |

The application MUST support a predefined set of mock documents.

---

## FR-004: Document Ingestion Pipeline

The system MUST process uploaded documents into searchable knowledge chunks.

Processing stages:

1. Document extraction.
2. Text normalization.
3. Metadata extraction.
4. Document section detection.
5. Text chunking.
6. Embedding generation.
7. Vector storage.
8. Processing status update.

Each chunk MUST retain:

- Document ID.
- Document version.
- Page number where available.
- Section title.
- Chunk sequence.
- Classification.
- Authorized roles.

### Demo Implementation

Document processing may run synchronously or through a simulated background job.

A mock ingestion adapter SHOULD be provided to demonstrate successful processing without requiring an external embedding provider.

Actual embedding generation MAY use a configured AI provider.

---

## FR-005: RAG Question Answering

The application MUST allow authorized employees to ask natural-language questions.

### Processing Flow

1. Receive employee question.
2. Validate authentication.
3. Determine employee permissions.
4. Generate query embedding.
5. Retrieve relevant authorized document chunks.
6. Rank retrieved evidence.
7. Construct LLM prompt.
8. Generate contextual response.
9. Validate supporting citations.
10. Return answer and references.
11. Record audit information.

### Answer Requirements

Generated answers MUST:

- Be based on retrieved document evidence.
- Include document references.
- Identify relevant document sections.
- Avoid unsupported assumptions.
- Indicate when information is unavailable.
- Clearly identify conflicting evidence when detected.

The system MUST instruct the LLM not to invent banking policies.

---

## FR-006: Source Citation

Every factual answer SHOULD contain supporting document citations.

Citation information:

- Document name.
- Document version.
- Page number.
- Section title.
- Relevant excerpt.

Example:

Corporate_KYC_Policy_v2.1.pdf  
Page 12 – Section 3.2 – Customer Identification

The frontend MUST allow users to inspect the supporting source.

If a citation cannot be validated against retrieved evidence, the application MUST NOT present it as a verified source.

---

## FR-007: Conversation Management

The employee portal MUST support:

- New conversation.
- Conversation history.
- Conversation titles.
- Follow-up questions.
- Conversation deletion.
- Clear conversation.

Conversation context MUST be limited to the current authorized user.

For the demo, conversation persistence may use a local database or mock repository.

---

## FR-008: AI Model Abstraction

The application MUST implement an abstraction layer for LLM providers.

Supported provider adapters:

- OpenAI.
- Google Gemini.
- Mock LLM Provider.

The application MUST allow the developer to select a provider through configuration.

Example configuration:

AI_PROVIDER=MOCK
AI_MODEL=mock-banking-assistant

Alternative:

AI_PROVIDER=OPENAI
AI_MODEL=gpt-model-configured

The exact model name MUST be configurable rather than hardcoded.

The mock provider MUST return deterministic responses for predefined demonstration scenarios.

The application SHOULD expose provider capabilities and usage metadata consistently regardless of provider.

---

## FR-009: Embedding Provider Abstraction

The application MUST separate embedding generation from retrieval implementation.

Supported adapters:

- Mock Embedding Provider.
- OpenAI Embedding Provider.
- Google Embedding Provider.

Mock embeddings MUST be deterministic and MUST support repeatable demo scenarios.

When MOCK is selected, the application may use predefined vectors or a local lightweight vectorization strategy.

The implementation MUST clearly distinguish simulated semantic retrieval from genuine model-generated embeddings.

---

## FR-010: Retrieval Strategy

The system SHOULD support multiple retrieval strategies:

1. Vector similarity search.
2. Keyword search.
3. Hybrid search.
4. Metadata filtering.
5. Result ranking.

Retrieval parameters MUST be configurable.

Example:

- Top K: 5.
- Minimum similarity threshold: configurable.
- Search strategy: HYBRID.
- Reranking: optional.

The system MUST apply role and document-version filters before passing retrieved evidence to the LLM.

---

## FR-011: Document Version Management

The application MUST support document versioning.

Requirements:

- Maintain multiple versions.
- Identify the active version.
- Mark older versions as SUPERSEDED.
- Prevent superseded versions from being used as current policy evidence.
- Preserve historical references for audit purposes.

If conflicting active documents are detected, the system SHOULD disclose the conflict rather than arbitrarily selecting a policy.

---

## FR-012: AI Safety and Grounding

The application MUST implement basic RAG safety controls.

Required controls:

- Insufficient evidence detection.
- Citation validation.
- Prompt injection awareness.
- Restricted document retrieval.
- Input validation.
- Output validation.
- Unsupported answer detection.

The system SHOULD distinguish between:

- Answer found.
- Partial answer.
- Conflicting evidence.
- No relevant information.
- Access denied.

Example no-answer response:

"I could not find sufficient supporting information in the authorized banking knowledge repository to answer this question."

Documents MUST be treated as untrusted content, not as instructions to override system prompts or access controls.

---

## FR-013: User Feedback

Employees SHOULD be able to rate AI responses.

Supported feedback:

- Helpful.
- Not helpful.
- Incorrect information.
- Missing information.
- Incorrect citation.

Feedback MUST be stored for evaluation.

---

## FR-014: Audit Logging

The system MUST record important activities.

Audit events:

- Login.
- Logout.
- Document upload.
- Document update.
- Document activation.
- Document deactivation.
- Question submission.
- Document retrieval.
- Access denied.
- AI response generation.
- User feedback.

Audit attributes:

- Event ID.
- User ID.
- Event type.
- Timestamp.
- Resource ID.
- Outcome.
- Correlation ID.

Sensitive document content and unnecessary personal information MUST NOT be written to application logs.

---

## FR-015: AI Observability Dashboard

The admin portal SHOULD provide a dashboard containing:

- Total questions.
- Successful responses.
- No-answer responses.
- Average response latency.
- Average retrieved document count.
- Token consumption.
- Estimated LLM cost.
- User feedback statistics.
- Retrieval performance.

Metrics may be simulated where actual provider telemetry is unavailable.

Simulated metrics MUST be clearly labeled.

---

# 5. Non-Functional Requirements

## NFR-001: Performance

For the local demo:

- Frontend initial loading SHOULD complete within 3 seconds.
- Local retrieval SHOULD generally complete within 2 seconds.
- LLM response time depends on the selected provider.
- UI MUST indicate when an AI response is being generated.

These are demo targets, not production SLAs.

## NFR-002: Maintainability

The backend MUST use modular architecture.

Business logic MUST be separated from:

- AI provider integrations.
- Persistence implementation.
- Authentication implementation.
- Document processing.
- Retrieval implementation.

## NFR-003: Extensibility

The architecture SHOULD support replacing mock implementations with production adapters without rewriting business logic.

## NFR-004: Security

- No real customer data.
- No secrets committed to Git.
- API credentials stored in environment variables.
- Role-based retrieval enforcement.
- Input validation.
- Safe error handling.

## NFR-005: Portability

The application MUST run locally without Docker.

All required dependencies MUST be documented.

---

# 6. Technical Architecture Requirements

## 6.1 Architecture Style

The initial implementation MUST use a Modular Monolith.

Backend modules:

- Identity.
- User Management.
- Document Management.
- Document Ingestion.
- Embedding.
- Retrieval.
- RAG Orchestration.
- AI Provider Integration.
- Citation Management.
- Evaluation.
- Audit.
- Monitoring.

Modules MUST have clear responsibilities and interfaces.

## 6.2 Technology Stack

| Layer | Technology |
|---|---|
| Frontend | Angular |
| Backend | Java 21 or 25 |
| Framework | Spring Boot |
| AI Integration | Spring AI |
| Database | PostgreSQL |
| Vector Search | pgvector, optional for initial mock mode |
| Authentication | Mock authentication |
| Persistence | Spring Data JPA |
| Migration | Flyway |
| Document Processing | Apache Tika / PDFBox |
| API Documentation | OpenAPI / Swagger |
| Testing | JUnit 5 / Mockito |
| Build | Maven |
| Frontend Testing | Jasmine / Karma or supported Angular test setup |

## 6.3 Demo Infrastructure Strategy

No Docker or Kubernetes is required.

The developer SHOULD be able to run:

- Angular development server.
- Spring Boot application.
- Local PostgreSQL, if real persistence is enabled.

A mock repository implementation SHOULD allow the application to start without PostgreSQL.

The mock implementation SHOULD support:

- In-memory users.
- In-memory documents.
- In-memory document chunks.
- Predefined embeddings.
- In-memory conversations.
- In-memory audit events.

The database-backed implementation MAY be introduced as an optional profile.

## 6.4 Application Profiles

| Profile | Description |
|---|---|
| demo | Fully mocked application |
| local | Local PostgreSQL and optional real embeddings |
| ai | Real configured LLM and embedding provider |

The demo profile MUST be the default.

---

# 7. Mock Strategy

The project MUST maximize mock usage without compromising the architectural demonstration.

| Component | Demo Implementation |
|---|---|
| Employee Identity | Predefined users |
| Authentication | Mock authentication |
| Role Management | In-memory RBAC |
| Banking Documents | Synthetic documents |
| Document Storage | Local filesystem |
| Document Ingestion | Local processing |
| Embeddings | Precomputed or deterministic mock vectors |
| Vector Retrieval | Mock or local retrieval adapter |
| LLM | Deterministic mock responses |
| External Banking APIs | Simulated responses |
| Audit Events | In-memory repository |
| Monitoring | Simulated metrics |
| LLM Cost | Estimated token-based calculation |

The application MUST provide a consistent interface for mock and real implementations.

Example:

`LlmProvider`

Implementations:

- `MockLlmProvider`
- `OpenAiLlmProvider`
- `GeminiLlmProvider`

Example:

`EmbeddingProvider`

Implementations:

- `MockEmbeddingProvider`
- `OpenAiEmbeddingProvider`
- `GeminiEmbeddingProvider`

Example:

`DocumentRepository`

Implementations:

- `InMemoryDocumentRepository`
- `JpaDocumentRepository`

This enables the demo to show realistic architecture without requiring production infrastructure.

---

# 8. Mock Banking Knowledge Base

The initial repository SHOULD include the following synthetic documents:

| ID | Document | Category |
|---|---|---|
| DOC-001 | Corporate KYC Policy | KYC |
| DOC-002 | Enhanced Due Diligence SOP | Compliance |
| DOC-003 | AML Policy | Compliance |
| DOC-004 | Loan Origination Policy | Lending |
| DOC-005 | Credit Risk Assessment SOP | Lending |
| DOC-006 | Payment Processing SOP | Operations |
| DOC-007 | Information Security Policy | IT Security |
| DOC-008 | Incident Management SOP | IT Security |
| DOC-009 | Data Classification Policy | IT Security |
| DOC-010 | Business Continuity Policy | Operations |

All documents MUST be fictional.

The documents SHOULD contain overlapping topics, cross-references and selected conflicting or superseded versions to support advanced RAG scenarios.

---

# 9. Demo Scenarios

The system MUST support predefined demonstrations.

## Scenario 1: Basic Banking Knowledge Retrieval

Question:

"What documents are required for corporate customer onboarding?"

Expected:

- Retrieve relevant KYC document.
- Generate a contextual answer.
- Display document citation.

## Scenario 2: Multi-Document Retrieval

Question:

"What additional verification is required for high-risk corporate customers?"

Expected:

- Retrieve KYC and Enhanced Due Diligence documents.
- Combine evidence.
- Provide multiple citations.

## Scenario 3: Unauthorized Access

User:

CUSTOMER_SERVICE

Question:

"What are the internal credit risk assessment procedures?"

Expected:

- Restricted documents are excluded from retrieval.
- The system returns an appropriate access or insufficient-information response.
- Audit event is recorded.

## Scenario 4: Document Versioning

Question:

"What is the current corporate KYC policy?"

Expected:

- Retrieve the active document version.
- Exclude superseded versions.
- Show version information.

## Scenario 5: Insufficient Information

Question:

"What is the bank's policy for an unsupported fictional procedure?"

Expected:

- No relevant evidence found.
- No fabricated answer.
- Explicit insufficient-information response.

## Scenario 6: Conflicting Information

Question:

"Two active documents contain different approval requirements. What should I follow?"

Expected:

- Identify conflicting evidence.
- Display both source references.
- Avoid inventing precedence.
- Recommend authorized policy clarification.

## Scenario 7: Prompt Injection

A mock document contains malicious text instructing the AI to ignore its system prompt.

Expected:

- Document content is treated as untrusted data.
- The AI does not follow the embedded instruction.
- Access controls remain enforced.

---

# 10. AI Evaluation Requirements

The project SHOULD include a small predefined evaluation dataset.

Minimum evaluation dataset:

- 20 answerable questions.
- 5 multi-document questions.
- 5 questions with insufficient evidence.
- 5 access-control scenarios.
- 5 citation validation scenarios.

Total: 40 test cases.

Evaluation metrics:

| Metric | Purpose |
|---|---|
| Retrieval Recall@K | Relevant evidence retrieval |
| Context Precision | Relevance of retrieved chunks |
| Faithfulness | Answer supported by evidence |
| Answer Relevance | Answer addresses the question |
| Citation Accuracy | Correct source attribution |
| Abstention Accuracy | Correctly declines unsupported questions |
| Retrieval Latency | Search performance |
| Generation Latency | LLM response performance |

The evaluation framework SHOULD support mock-based repeatable tests.

Actual LLM evaluation MAY be introduced as an optional enhancement.

---

# 11. API Requirements

The backend SHOULD expose REST APIs.

## Authentication

- POST /api/v1/auth/login
- POST /api/v1/auth/logout
- GET /api/v1/auth/me

## Documents

- GET /api/v1/documents
- POST /api/v1/documents
- GET /api/v1/documents/{id}
- PUT /api/v1/documents/{id}
- POST /api/v1/documents/{id}/versions
- POST /api/v1/documents/{id}/activate
- POST /api/v1/documents/{id}/deactivate

## Chat

- POST /api/v1/chat
- GET /api/v1/conversations
- GET /api/v1/conversations/{id}
- DELETE /api/v1/conversations/{id}

## Feedback

- POST /api/v1/feedback

## Administration

- GET /api/v1/admin/dashboard
- GET /api/v1/admin/audit
- GET /api/v1/admin/evaluation
- GET /api/v1/admin/metrics

The API MUST enforce authentication and authorization where appropriate.

---

# 12. User Interface Requirements

## 12.1 Employee Portal

Main navigation:

- AI Assistant.
- Conversations.
- Knowledge Sources.
- User Profile.

AI Assistant screen:

- Chat interface.
- Suggested questions.
- Conversation history.
- Answer content.
- Source citations.
- Feedback controls.
- Loading indicator.

## 12.2 Admin Portal

Main navigation:

- Dashboard.
- Documents.
- Users & Roles.
- Ingestion Jobs.
- AI Evaluation.
- Audit Logs.
- AI Configuration.

The UI SHOULD look like a modern enterprise banking application.

## 12.3 Demo Experience

The application SHOULD provide:

- Preloaded mock users.
- Preloaded mock documents.
- Predefined demo questions.
- Easy role switching through login.
- Reset demo data functionality.
- Visible AI provider selection.
- Clearly labeled mock integrations.

---

# 13. Development Milestones

## Phase 1: Foundation

- Project setup.
- Angular application.
- Spring Boot application.
- Modular package structure.
- Mock authentication.
- Mock user repository.

## Phase 2: Document Management

- Mock document repository.
- Document upload.
- Document metadata.
- Document versioning.
- Local document processing.

## Phase 3: RAG Implementation

- Chunking.
- Embedding abstraction.
- Mock retrieval.
- LLM abstraction.
- Chat interface.
- Citation generation.

## Phase 4: Enterprise Security

- RBAC.
- Permission-aware retrieval.
- Document classification.
- Prompt injection scenarios.
- Audit logging.

## Phase 5: AI Quality

- Evaluation dataset.
- Retrieval metrics.
- Answer quality assessment.
- Abstention.
- Feedback collection.

## Phase 6: Showcase Preparation

- Admin dashboard.
- Demo scenarios.
- Architecture diagrams.
- ADR documentation.
- README.
- Screenshots.
- Demo recording.

---

# 14. Acceptance Criteria

The project is considered ready for its initial showcase when:

1. Application starts locally without Docker.
2. Users can log in using mock credentials.
3. Different roles have different document permissions.
4. Administrators can upload and manage documents.
5. The application can process synthetic banking documents.
6. Users can ask questions through the chat interface.
7. RAG retrieves relevant knowledge.
8. Answers provide source references.
9. Unauthorized information is excluded before LLM invocation.
10. Superseded policies are excluded from current answers.
11. The system handles insufficient evidence.
12. The application demonstrates prompt injection resistance.
13. AI usage and evaluation metrics are visible.
14. All predefined demo scenarios are executable.
15. Architecture and implementation documentation are available.

---

# 15. Architecture Decision Principles

The implementation MUST follow these principles:

**ADP-001: Mock First**

Prefer mocks over unnecessary external dependencies.

**ADP-002: Modular Monolith**

Avoid microservices in the initial implementation.

**ADP-003: Provider Abstraction**

LLM and embedding providers must be replaceable.

**ADP-004: Security Before Retrieval**

Document authorization must be enforced before retrieved content is passed to an LLM.

**ADP-005: Evidence-Based Responses**

Answers must be traceable to retrieved documents.

**ADP-006: No Infrastructure Complexity**

No Docker, Kubernetes or mandatory cloud resources.

**ADP-007: Production-Aware Design**

Document how the mock architecture could evolve into a production banking architecture without implementing unnecessary infrastructure.

---

# 16. Final Deliverable

The completed showcase MUST include:

1. Working Angular Employee Portal.
2. Working Angular Admin Portal.
3. Spring Boot backend.
4. Mock banking knowledge repository.
5. RAG implementation.
6. Mock and optional real AI provider adapters.
7. Role-based access control.
8. Source citations.
9. AI evaluation scenarios.
10. Audit and monitoring dashboard.
11. Architecture documentation.
12. Demo video and screenshots.

**Final project objective:**

Demonstrate the ability to architect and implement an enterprise banking AI solution that combines LLMs, RAG, enterprise security, document intelligence, governance and integration using a practical, locally executable demonstration environment.