# ADR 0001: Modular Monolith and Mock-First Demo

- **Status:** Accepted
- **Date:** 2026-12-23

## Context

BankMind AI is a local architecture showcase. It must demonstrate permission-aware RAG and
banking knowledge retrieval without requiring Docker, a hosted database, external model credentials,
or a production AI provider.

## Decision

Use a Spring Boot modular monolith with an Angular frontend. Keep identity, documents, ingestion,
retrieval, chat, quality, and audit as logical modules inside one deployable backend process.

Use in-memory repositories and deterministic mock embedding/LLM providers for the demo profile.
Keep external-provider boundaries behind interfaces so future implementations can replace mocks
without changing RAG orchestration.

## Consequences

- The demo starts locally and resets all demo state on backend restart.
- Authentication, conversations, documents, feedback, metrics, and audit data are not durable.
- Authorization is enforced in retrieval, independently of frontend behavior.
- The architecture remains small enough for demonstration while preserving production migration
  boundaries for persistence and AI providers.
- Real external models require additional configuration, guardrails, observability, and security
  review before use.
