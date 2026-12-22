# BankMind AI
# Architecture Overview

### Enterprise Banking Knowledge Intelligence Platform
### Architecture Style:Modular Monolith
### Deployment Model: Local Development Environment
### Infrastructure Strategy: Mock-first, no Docker

---

# 1. Architecture Vision

## 1.1 Purpose

BankMind AI demonstrates how Retrieval-Augmented Generation (RAG) can be integrated into an enterprise banking environment.

The solution provides a centralized knowledge intelligence platform where authorized banking employees can retrieve information from internal banking policies, operational procedures and technical documentation using natural language.

The architecture prioritizes:

- Secure knowledge retrieval.
- Explainable AI responses.
- Document-level authorization.
- LLM provider independence.
- AI observability.
- Modular and maintainable implementation.
- Production architecture extensibility.

## 1.2 Architecture Objectives

| Objective | Architectural Approach |
|---|---|
| Simple demonstration | Modular monolith |
| Fast development | Mock-first implementation |
| AI integration | Spring AI abstraction |
| Provider independence | Adapter pattern |
| Enterprise security | Permission-aware retrieval |
| Knowledge traceability | Document-level citations |
| Low infrastructure cost | Local execution |
| Future scalability | Replaceable infrastructure adapters |

## 1.3 Architecture Principles

### AP-001: Mock First

External services MUST have mock implementations.

### AP-002: Modular Monolith

Business capabilities MUST be separated into logical modules without introducing unnecessary distributed services.

### AP-003: Provider Independence

LLM and embedding providers MUST be replaceable without modifying core business logic.

### AP-004: Security Before Retrieval

Authorization MUST be enforced before document chunks are included in the LLM context.

### AP-005: Evidence-Based AI

The system MUST prioritize retrieved document evidence over model-generated assumptions.

### AP-006: Local First

The complete demo MUST run on a developer workstation without Docker or Kubernetes.

### AP-007: Production-Aware Design

The architecture SHOULD document a migration path toward enterprise production deployment.

---

# 2. High-Level Architecture

## 2.1 System Context

BankMind AI interacts with four primary actors:

1. Bank Employee.
2. Compliance Officer.
3. System Administrator.
4. AI Model Provider.

The system also interacts with a simulated banking knowledge repository.

### System Context Diagram

```mermaid
flowchart TB
    Employee[Bank Employee]
    Compliance[Compliance Officer]
    Admin[System Administrator]

    BankMind[BankMind AI Platform]

    LLM[LLM Provider]
    Knowledge[Banking Knowledge Repository]

    Employee --> BankMind
    Compliance --> BankMind
    Admin --> BankMind

    BankMind --> LLM
    BankMind --> Knowledge
```

The AI provider is an external dependency, while the banking knowledge repository is managed by BankMind AI.

For the initial demonstration, both can use mock implementations.

---

# 3. Application Architecture

## 3.1 Architecture Style

BankMind AI uses a Modular Monolith architecture.

The application consists of:

- Angular frontend.
- Spring Boot backend.
- In-memory repositories by default.
- Optional local PostgreSQL persistence.
- Replaceable AI provider adapters.

The application is deployed as a single backend process and a frontend development server.

The logical modules are independent in terms of responsibility, but they execute within the same application.

## 3.2 Component Architecture

```mermaid
flowchart TB
    subgraph UI["Presentation Layer"]
        EMP[Employee Portal]
        ADM[Admin Portal]
    end

    subgraph APP["Spring Boot Application"]
        AUTH[Identity Module]
        DOC[Document Module]
        ING[Ingestion Module]
        CHAT[Chat Module]
        RAG[RAG Orchestration]
        RET[Retrieval Module]
        CITE[Citation Module]
        EVAL[Evaluation Module]
        AUDIT[Audit Module]
        OBS[Observability Module]
    end

    subgraph AI["AI Provider Layer"]
        LLM[LLM Adapter]
        EMB[Embedding Adapter]
    end

    subgraph DATA["Data Access Layer"]
        USERDB[User Repository]
        DOCDB[Document Repository]
        VECDB[Vector Repository]
        CONVDB[Conversation Repository]
        AUDDB[Audit Repository]
    end

    EMP --> AUTH
    EMP --> CHAT
    ADM --> DOC
    ADM --> EVAL

    CHAT --> RAG
    DOC --> ING
    ING --> EMB
    RAG --> RET
    RET --> VECDB
    RET --> AUTH
    RAG --> LLM
    RAG --> CITE

    AUTH --> USERDB
    DOC --> DOCDB
    CHAT --> CONVDB
    AUDIT --> AUDDB

    CHAT --> AUDIT
    DOC --> AUDIT
    RAG --> OBS
    EVAL --> OBS
```

## 3.3 Backend Modules

| Module | Responsibility |
|---|---|
| Identity | Authentication and authorization |
| User Management | Employee accounts and roles |
| Document Management | Upload, metadata and versioning |
| Ingestion | Text extraction and chunking |
| Embedding | Vector generation |
| Retrieval | Search and ranking |
| RAG Orchestration | AI question-answering workflow |
| AI Provider | LLM and embedding integration |
| Citation | Source references and verification |
| Conversation | Chat history and context |
| Evaluation | Retrieval and response quality |
| Audit | User and system activity |
| Observability | AI metrics and operational metrics |

## 3.4 Module Interaction Rules

1. Controllers MUST NOT contain business logic.
2. Modules SHOULD communicate through application services or defined interfaces.
3. The RAG module MUST NOT directly depend on a specific LLM vendor.
4. Retrieval MUST enforce authorization independently of frontend restrictions.
5. Persistence implementations MUST be hidden behind repository interfaces.
6. AI provider implementations MUST be replaceable.
7. Audit events SHOULD be generated by application services.

---

# 4. RAG Architecture

RAG is the core capability of BankMind AI.

The architecture separates knowledge ingestion from question answering.

## 4.1 Document Ingestion Architecture

```mermaid
flowchart TB
    Upload[Document Upload]
    Validate[File Validation]
    Extract[Text Extraction]
    Normalize[Text Normalization]
    Metadata[Metadata Extraction]
    Chunk[Document Chunking]
    Embed[Embedding Generation]
    Store[Vector and Metadata Storage]
    Publish[Publish Document]

    Upload --> Validate
    Validate --> Extract
    Extract --> Normalize
    Normalize --> Metadata
    Metadata --> Chunk
    Chunk --> Embed
    Embed --> Store
    Store --> Publish
```

### Processing Responsibilities

**Document Upload**

Accept supported PDF, DOCX, TXT and Markdown files.

**Text Extraction**

Extract document content and page information where available.

**Text Normalization**

Remove unnecessary formatting and normalize extracted content.

**Metadata Extraction**

Capture:

- Document ID.
- Version.
- Category.
- Classification.
- Department.
- Effective date.
- Allowed roles.

**Document Chunking**

Split documents into manageable sections while retaining source metadata.

**Embedding Generation**

Generate embeddings through an interchangeable embedding provider.

**Storage**

Store:

- Original documents.
- Extracted text.
- Chunk metadata.
- Embeddings.
- Document version information.

**Publishing**

Make the document available to authorized retrieval operations only after successful processing and activation.

## 4.2 Question Answering Architecture

```mermaid
flowchart TB
    Question[Employee Question]
    Auth[Authentication]
    Permission[Determine User Permissions]
    QueryEmbed[Query Embedding]
    Search[Hybrid Retrieval]
    Filter[Permission and Version Filtering]
    Rerank[Result Ranking]
    Context[Context Construction]
    Prompt[Grounded Prompt]
    LLM[LLM Generation]
    Validate[Citation and Answer Validation]
    Response[Answer with Citations]

    Question --> Auth
    Auth --> Permission
    Permission --> QueryEmbed
    QueryEmbed --> Search
    Search --> Filter
    Filter --> Rerank
    Rerank --> Context
    Context --> Prompt
    Prompt --> LLM
    LLM --> Validate
    Validate --> Response
```

### Retrieval Strategy

The initial implementation SHOULD support:

1. Keyword retrieval.
2. Vector similarity retrieval.
3. Metadata filtering.
4. Hybrid result ranking.

For demo mode, retrieval may use deterministic mock results.

For real AI mode, retrieval can use actual embeddings and PostgreSQL with pgvector.

### Security Requirement

Document authorization MUST happen before retrieved content is passed to the LLM.

The LLM MUST NOT be responsible for deciding whether an employee is allowed to access a document.

---

# 5. AI Provider Architecture

## 5.1 Provider Abstraction

BankMind AI MUST support multiple AI providers through adapter interfaces.

```mermaid
flowchart TB
    RAG[RAG Orchestrator]

    LLMInterface[LLM Provider Interface]
    EmbInterface[Embedding Provider Interface]

    subgraph LLM["LLM Implementations"]
        MOCK[Mock LLM]
        OPENAI[OpenAI]
        GEMINI[Google Gemini]
    end

    subgraph EMB["Embedding Implementations"]
        MOCKE[Mock Embedding]
        OPENAIE[OpenAI Embedding]
        GEMINIE[Google Embedding]
    end

    RAG --> LLMInterface
    RAG --> EmbInterface

    LLMInterface --> MOCK
    LLMInterface --> OPENAI
    LLMInterface --> GEMINI

    EmbInterface --> MOCKE
    EmbInterface --> OPENAIE
    EmbInterface --> GEMINIE
```

## 5.2 LLM Provider Interface

Conceptual interface:

```java
public interface LlmProvider {

    LlmResponse generate(
        LlmRequest request
    );

    ProviderMetadata getMetadata();
}
```

Implementations:

- MockLlmProvider.
- OpenAiLlmProvider.
- GeminiLlmProvider.

The interface MUST abstract:

- Prompt submission.
- Response generation.
- Token usage.
- Model metadata.
- Provider errors.

## 5.3 Embedding Provider Interface

Conceptual interface:

```java
public interface EmbeddingProvider {

    List<Float> generateEmbedding(
        String text
    );

    int getDimensions();
}
```

Implementations:

- MockEmbeddingProvider.
- OpenAiEmbeddingProvider.
- GeminiEmbeddingProvider.

Mock embeddings MUST be deterministic.

The system MUST validate embedding dimensions before storing or comparing vectors.

## 5.4 Provider Selection

Provider selection MUST be configuration-driven.

Example:

```properties
bankmind.ai.provider=MOCK
bankmind.ai.embedding.provider=MOCK
bankmind.ai.model=mock-banking-assistant
```

Alternative configuration:

```properties
bankmind.ai.provider=OPENAI
bankmind.ai.embedding.provider=OPENAI
bankmind.ai.model=${AI_MODEL}
```

API credentials MUST be supplied through environment variables and MUST NOT be committed to source control.

---

# 6. Data Architecture

## 6.1 Logical Data Model

```mermaid
erDiagram
    USER ||--o{ CONVERSATION : owns
    CONVERSATION ||--o{ MESSAGE : contains
    DOCUMENT ||--o{ DOCUMENT_VERSION : has
    DOCUMENT_VERSION ||--o{ DOCUMENT_CHUNK : contains
    DOCUMENT_CHUNK ||--o{ CITATION : supports
    MESSAGE ||--o{ CITATION : references
    USER ||--o{ AUDIT_EVENT : generates
    USER ||--o{ FEEDBACK : submits
    MESSAGE ||--o{ FEEDBACK : receives

    USER {
        string user_id
        string username
        string role
        string department
    }

    DOCUMENT {
        string document_id
        string name
        string category
        string classification
        string status
    }

    DOCUMENT_VERSION {
        string version_id
        string version_number
        date effective_date
        string status
    }

    DOCUMENT_CHUNK {
        string chunk_id
        string content
        int page_number
        string section
    }

    CONVERSATION {
        string conversation_id
        string user_id
        datetime created_at
    }

    MESSAGE {
        string message_id
        string conversation_id
        string content
        string message_type
    }

    CITATION {
        string citation_id
        string document_id
        string chunk_id
    }

    AUDIT_EVENT {
        string event_id
        string event_type
        datetime timestamp
    }

    FEEDBACK {
        string feedback_id
        string rating
        string comment
    }
```

## 6.2 Storage Strategy

| Data | Demo