# ADR-0001: Record architecture decisions as ADRs

- **Status:** Accepted (template baseline)
- **Date:** 2026-12-27
- **Deciders:** OpenCode `architect` (proposal), user (acceptance)
- **Related:** `docs/WORKFLOW.md`, `.agents/skills/project-architecture/SKILL.md`

## Context

The project is delivered by three agents (OpenCode architect, Codex Android developer, Antigravity QA). Implementation choices that affect modules, APIs, persistence, dependencies, design tokens or security need a durable, reviewable record. Chat history is not reliable across sessions, models or tools.

## Decision

Record significant decisions in `docs/adr/NNNN-<short-slug>.md` using `docs/adr/TEMPLATE.md`.

- OpenCode `architect` writes and updates ADRs; Codex and Antigravity provide implementation/QA constraints as input.
- Use statuses: `Proposed`, `Accepted`, `Deprecated`, `Superseded by ADR-NNNN`.
- An ADR is required for: module boundaries, data schemas/migrations, API contracts, dependency additions/upgrades requiring approval, design-system/token architecture, navigation architecture, security/permission changes and any deviation from documented architecture.
- Code and docs both matter: if implementation diverges, document the gap and either fix code or supersede the ADR.

## Consequences

- Positive: traceable reasoning; future agents can read accepted decisions without guessing; reviewable documentation changes.
- Negative: small documentation overhead; ADRs must be kept current after QA-verified changes.
- Follow-up: add an ADR for the actual app stack once requirements and Gradle skeleton exist.
