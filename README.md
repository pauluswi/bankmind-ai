# BankMind AI

![Java 21+](https://img.shields.io/badge/Java-21%2B-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot 4.2.1](https://img.shields.io/badge/Spring_Boot-4.2.1-6DB33F?logo=springboot&logoColor=white)
![Angular 20](https://img.shields.io/badge/Angular-20-DD0031?logo=angular&logoColor=white)
![Mock first](https://img.shields.io/badge/Approach-mock--first-4C6A92)
![No Docker](https://img.shields.io/badge/Infrastructure-no_Docker-2496ED?logo=docker&logoColor=white)

## Introduction

BankMind AI is a local, demo-first showcase of a banking knowledge assistant built around
Retrieval-Augmented Generation (RAG). Employees ask questions about fictional banking policies;
the application retrieves evidence they are authorized to see and returns an answer with
inspectable citations. Administrators can upload documents, manage versions, and review audit
events.

The project demonstrates how RAG, role-based document access, version-aware retrieval, provider
abstraction, and citation validation fit together in a modular monolith. It favors deterministic
mocks and in-memory repositories so the complete demo runs locally without Docker or external AI
credentials. This is an architecture and implementation demo, not a production banking system.

## Why banks need this

Bank employees need quick, dependable answers from a large and frequently changing body of
policies, procedures, and product guidance. When that knowledge is scattered across documents,
finding the right answer takes time—and using outdated or unauthorized guidance can create
operational and compliance risks.

A permission-aware knowledge assistant can make approved information easier to find while
showing the source behind each answer. BankMind AI demonstrates that approach with role-based
access, active document versions, citations, and audit events. These capabilities are intended
to illustrate the design; this demo does not replace a bank's governed systems or controls.

## Architecture

```mermaid
flowchart LR
    Employee[Bank employee] --> UI[Angular employee chat portal]
    UI --> API[Spring Boot REST API]
    Admin[System administrator] -->|authorized admin session| API

    subgraph Backend["Spring Boot modular monolith"]
        Identity[Identity and RBAC]
        Documents[Document management]
        Ingestion[Tika extraction and chunking]
        Chat[Chat and conversations]
        RAG[RAG orchestration]
        Filter[Role and active-version filters]
        Retrieval[Hybrid retrieval]
        Citation[Citation validation]
        Audit[Audit events]
    end

    subgraph Adapters["Replaceable demo adapters"]
        Embedding[Deterministic mock embeddings]
        LLM[Deterministic mock LLM]
    end

    subgraph Stores["In-memory demo repositories"]
        UserStore[Users]
        DocumentStore[Documents and chunks]
        ConversationStore[Conversations]
        AuditStore[Audit events]
    end

    API --> Identity
    API --> Documents
    API --> Chat
    Identity --> UserStore
    Identity -->|authenticated role| Filter
    Documents --> Ingestion
    Ingestion --> DocumentStore
    Documents --> DocumentStore
    Chat --> RAG
    Chat --> ConversationStore
    RAG --> Filter
    Filter -->|authorized active chunks only| Retrieval
    DocumentStore --> Retrieval
    Retrieval --> Embedding
    Retrieval -->|ranked evidence| LLM
    LLM --> Citation
    Retrieval --> Citation
    Citation -->|answer with verified sources| API
    Chat --> Audit
    Documents --> Audit
    Identity --> Audit
    Audit --> AuditStore
```

The Angular portal calls the Spring Boot API; business capabilities remain modules in one
backend process. For every question, the backend filters by the signed-in user's role and active
document version before retrieving evidence for the mock LLM. Citations are checked against
retrieved chunks before returning an answer. Document ingestion and all repositories run locally;
the mock adapters can later be replaced without changing the overall flow.

The default demo profile uses in-memory sample data. No Docker or external AI service is needed.

## Frontend preview

The employee portal presents authorized answers with inspectable source citations and clearly
labels the mock provider and response status.

![BankMind AI employee portal showing a cited answer](frontend/docs/screenshots/03-authorized-answer.png)

For the complete login, role-abstention, administrator dashboard, evaluation, and reset journey,
see the [frontend UI guide](frontend/README.md).

## Local demo

Java 21+ and Node.js 20+ are required.

Start both local services with one command:

```bash
./demo.sh
```

The script builds and launches the backend and frontend, waits for both to be ready, and writes logs and PID files under the ignored `.demo/` directory. Use `./demo.sh stop`, `./demo.sh status`, or `./demo.sh logs` to manage the demo. It will not stop services that it did not launch.

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

The demo backend runs at `http://localhost:8081`.

### Frontend

```bash
cd frontend
npm start
```

The frontend runs at `http://localhost:4200`.

The default `demo` profile seeds ten fictional policy documents plus an administrator-only
prompt-injection test fixture, and stores users, sessions, documents, versions, extracted text,
and ingestion chunks in memory. Restarting the backend resets these demo records. Uploads
accept PDF, DOCX, TXT, and Markdown files up to 10 MB.

## Document API

Document reads require the `X-Session-Id` returned by login. Document management operations
require the `ADMIN` demo user. Ingestion extracts and normalizes text synchronously, detects
Markdown sections, and creates chunks with version, classification, and access-role metadata.

- `GET /api/v1/documents` and `GET /api/v1/documents/{id}` return only role-authorized metadata.
- `POST /api/v1/documents` accepts multipart `metadata` JSON and a `file`; new versions begin as `DRAFT`.
- `PUT /api/v1/documents/{id}` updates document metadata.
- `POST /api/v1/documents/{id}/versions` adds an ingested draft version.
- `POST /api/v1/documents/{id}/activate` activates the newest draft.
- `POST /api/v1/documents/{id}/versions/{versionId}/activate` activates a selected version.
- `POST /api/v1/documents/{id}/deactivate` deactivates the active version.

Activation supersedes the prior active version. Superseded versions and extracted document
content remain available in the in-memory repository for historical traceability; response
DTOs expose version status and processing counts, not the extracted text.

## RAG chat

The employee portal supports chat, follow-up questions, conversation history, and source
inspection. `POST /api/v1/chat` requires `X-Session-Id` and accepts a `question` plus an optional
`conversationId`. Conversation list, detail, creation, and deletion are under
`/api/v1/conversations`; each conversation is private to its creating user.

The demo RAG flow uses role- and version-filtered hybrid retrieval, deterministic hashing-based
mock embeddings, citation validation against retrieved chunks, and a deterministic mock LLM
that returns evidence excerpts rather than making external model calls. If authorized evidence
is missing or no returned citation matches retrieved evidence, the API abstains. Provider,
model, retrieval strategy, top-K, and minimum score are configurable through `AI_PROVIDER`,
`AI_MODEL`, `AI_EMBEDDING_PROVIDER`, `RETRIEVAL_STRATEGY`, and backend properties. Only `MOCK`
providers are implemented in this demo.

## Feedback and AI quality

Employees can rate an assistant response as helpful, not helpful, incorrect information, missing
information, or incorrect citation. Feedback is kept in memory, scoped to the signed-in user and
answer, and summarized in administrator metrics.

Administrators can run the repeatable 40-case mock evaluation and view local demo metrics:

- `GET /api/v1/admin/evaluation` reports retrieval Recall@5, context precision, evidence support,
  answer relevance, citation accuracy, abstention accuracy, access-control pass rate, and latency.
- `GET /api/v1/admin/metrics` summarizes question outcomes, estimated tokens, response latency,
  citation counts, and feedback categories.
- `POST /api/v1/feedback` submits a rating for an assistant message.

The evaluation set covers 20 answerable questions, 5 multi-document questions, 5 insufficient
evidence questions, 5 access-control scenarios, and 5 citation-validation scenarios. The checks
and AI telemetry are deterministic/local heuristics; evidence support is a faithfulness proxy, and
estimated tokens and provider cost are simulated. These numbers are for demonstrating repeatable
quality checks, not production model evaluation.

## Showcase demo

The administrator portal view provides a demo dashboard, run-evaluation control, and demo reset.
Use the [demo scenarios](docs/DEMO-SCENARIOS.md) to demonstrate role separation, active versions,
abstention, prompt-injection handling, feedback, and quality checks. The architectural decision
is documented in [ADR 0001](docs/adr/0001-modular-monolith-and-mock-first.md).

Administrator endpoints include:

- `GET /api/v1/admin/dashboard`
- `GET /api/v1/admin/evaluation`
- `GET /api/v1/admin/metrics`
- `GET /api/v1/admin/audit`
- `POST /api/v1/admin/demo/reset`

## Security demo

The backend enforces the document role matrix for document reads and filters role permissions,
active version, and effective dates before chunks can reach the LLM adapter. The
`/api/v1/admin/audit` endpoint is restricted to administrators; audit records exclude session
tokens and document/chat contents. Non-admin document-management and audit attempts are recorded
as access denials. Demo session authentication is in-memory and is not production authentication.

The administrator-only `DOC-011` fixture contains a clearly fictional hostile instruction.
The mock provider returns source text as untrusted quoted data and has no capability to execute
document or user instructions. The fixture demonstrates the mock boundary; it is not a guarantee
of prompt-injection resistance for future external model providers.

## Demo users

| Username | Password | Role |
|---|---|---|
| admin | demo123 | ADMIN |
| john.cs | demo123 | CUSTOMER_SERVICE |
| mary.credit | demo123 | CREDIT_OFFICER |
| david.comp | demo123 | COMPLIANCE_OFFICER |
| peter.it | demo123 | IT_ADMIN |
