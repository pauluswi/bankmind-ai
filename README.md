# BankMind AI

Demo-first banking knowledge intelligence platform. The project uses a Spring Boot modular monolith and Angular frontend with mock infrastructure; no Docker is required.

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
