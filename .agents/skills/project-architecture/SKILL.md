---
name: project-architecture
description: >-
  Use when designing or implementing the architecture of this native Android app: module and package
  layout, UI/state/data layering, ViewModel and UI state, state hoisting, navigation, Room/DataStore,
  API contracts, coroutines, dependency injection, error handling, offline behavior, build variants and
  testability seams. Keeps code consistent with docs/ARCHITECTURE.md and existing modules.
---

# Project Architecture

## Purpose
Provide clear, testable boundaries for Kotlin + Jetpack Compose + Material 3 work, matching the project's
declared architecture and existing module layout. When the existing codebase is coherent but differs
from the default below, follow the codebase and update `docs/ARCHITECTURE.md` (OpenCode).

## When to use
- OpenCode: writing or revising `docs/ARCHITECTURE.md`, module plans, API/DB contracts, ADRs.
- Codex: adding feature modules, screens, ViewModels, repositories, data sources, navigation, DI or
  changing state/data flow.
- Antigravity: checking whether the implementation respects documented architecture and layers.

## Default structure (adapt to the real project)
```text
:app                         app entry, navigation host, DI wiring
:core:design-system          theme, tokens, shared components
:core:common                 dispatchers, result/error types, small utilities
:core:data (or :core:database, :core:network)  Room, DataStore, shared data sources, API clients + DTOs
:feature:<name>              screen composable + ViewModel + UiState + repository interface/use cases
```
- Inside a module, prefer package-by-feature. Do not spread one feature across unrelated packages.
- Dependency direction: UI → domain/state → data interfaces; data implementations depend on Room/HTTP;
  `core:design-system` depends only on Compose/theme code, never on features or data.
- Feature modules do not depend on each other; share through `core/*` or declare a new module with an ADR.
- Gradle versions come from `gradle/libs.versions.toml`; never inline versions. Do not add a new library
  without user approval.

## UI state and state hoisting
- Use unidirectional data flow: ViewModel exposes immutable `UiState` as `StateFlow`; composables send
  events/callbacks up. Collect with lifecycle awareness (`collectAsStateWithLifecycle`).
- Model screen states explicitly (loading / empty / content / error; one-off effects via a documented
  channel/flow mechanism — avoid duplicated navigation/event delivery).
- Hoist state so composables are stateless when reused; keep state in the smallest scope that owns it.
- Hold navigation arguments and process-death-critical state via `SavedStateHandle`, not globals.

## Navigation
- Follow the existing navigation stack (Navigation Compose / Navigation 3). Define routes centrally and
  pass IDs/args, not complex objects. Never trigger navigation from inside composition; use callbacks or
  effects. Deep links and back behavior belong in `docs/ARCHITECTURE.md`.

## Data, persistence and network
- Room: entities/DAOs/database; export schemas; never use destructive migration in production. Queries
  off the main thread; expose `Flow` where observation is needed.
- DataStore for preferences; do not add SharedPreferences for new code unless the project already uses it.
- API contracts in `docs/ARCHITECTURE.md`: endpoints, request/response fields, auth, error model,
  pagination, timeouts/retries. Keep DTOs in the data layer; map DTO ↔ domain explicitly.
- Repository interfaces live where tests can fake them (domain/common); implementations in data. Offline
  and caching strategy (source of truth, invalidation, logout cleanup) must be documented.

## Concurrency and DI
- Follow `kotlin-concurrency-and-flow` conventions: inject dispatchers/clocks, never block the main
  thread, scope work to ViewModel/repository lifetimes, avoid `runBlocking` in app code.
- Use the DI mechanism already in the project (Hilt/Koin/manual). Constructor-inject interfaces so
  ViewModel tests use fakes without Android dependencies.

## Errors and security
- Handle failures at boundaries (repository/API) into a domain error/result type; map to clear UI copy.
- No logging of secrets/PII; no telemetry/analytics without user approval.
- Least-privilege permissions, exported components and network security config follow
  `android-permissions-security` when available; verify manifest changes in review.

## Testing seams
- ViewModel/state logic is testable with fake repositories and a test dispatcher.
- Repository mapping and DB/DAO logic is testable in JVM/instrumented tests.
- Compose UI tests cover critical interactions and state rendering where practical.

## Workflow
1. Read `AGENTS.md`, `docs/SPEC.md`, `docs/ARCHITECTURE.md`, ADRs, `docs/CODEBASE_MAP.md`, build files.
2. Map the requested change to existing layers; list files to add/modify; note ADR need.
3. OpenCode updates architecture docs/ADR before implementation when the design changes.
4. Codex implements in thin increments with tests; records deviations in the task handoff.
5. OpenCode updates architecture docs after verified QA; QA confirms documented behavior.

## Done when
- Code follows the documented module/layer rules and state flow.
- New modules/dependencies/DB or API changes have an ADR and matching `docs/ARCHITECTURE.md` entry.
- State/data logic can be tested without a device; no architectural drift is left undocumented.
