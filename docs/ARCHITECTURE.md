# ARCHITECTURE — [App / Module Name]

> Template. Owned by OpenCode `architect`. Describe the architecture actually implemented or planned; link ADRs and task IDs. Do not invent components that are not present or explicitly planned.

## 1. Overview
- Product/module purpose: [summary]
- Platform/stack: Android, Kotlin, Jetpack Compose, Material 3; Gradle version catalog at `gradle/libs.versions.toml`.
- Key constraints: [offline-first, privacy, performance, permissions, minSdk].

## 2. Module and layer map
| Module / package | Responsibility | Depends on | Public surface |
|---|---|---|---|
| `:app` | [entry point, navigation shell] | [modules] | [activities/root] |
| `:core:designsystem` (if present) | [theme/tokens/components] | [compose] | [tokens/components] |
| `:feature:<name>` (if present) | [feature UI/state] | [core/domain] | [screen entry] |
| `:core:data` / `:core:database` (if present) | [repositories/Room] | [room, network] | [repository interfaces] |

**Dependency rules**
- UI → domain/data via interfaces; feature modules do not depend on each other directly.
- Design system has no feature/data dependencies.
- Keep boundaries matching existing repository layout; record deliberate deviations in an ADR.

## 3. UI architecture
- Pattern: [e.g., UDF with ViewModel + immutable UiState `StateFlow`].
- State ownership: [state hoisting rules; ViewModel scopes; saved state].
- Effects: [one-shot events, navigation, snackbars; no duplicated event delivery].
- Navigation: [Navigation Compose / Navigation 3; routes, deep links, back handling].
- Design system: see `docs/DESIGN.md`; tokens/components in [paths].

## 4. Data and persistence
### Room
| Entity | Fields | Keys/indices | Relations | Migration policy |
|---|---|---|---|---|
| [Entity] | [fields] | [keys] | [relations] | [version/migration] |

### DataStore / preferences
| Key | Type | Default | Purpose | Sensitivity |
|---|---|---|---|---|
| [key] | [type] | [default] | [purpose] | [none/public/private] |

### Repositories / offline policy
- Repository contracts and implementations: [paths].
- Cache/source-of-truth policy, refresh, retries, retention, logout cleanup: [details].

## 5. API contracts
| Endpoint / operation | Method/transport | Request | Response | Auth | Errors/retries/timeouts |
|---|---|---|---|---|---|
| [name] | [HTTPS/JSON/etc.] | [DTO/fields] | [DTO/fields] | [auth] | [mapping] |

- DTO ↔ domain mapping: [paths/tools].
- Error model: [types, user-facing messages, retry policy].
- Versioning/backward compatibility: [rules].

## 6. Cross-cutting concerns
- **Coroutines/Flow:** dispatcher injection, scope ownership, cancellation, no `runBlocking` on main.
- **Dependency injection:** [Hilt/Koin/manual — match project].
- **Error handling/logging:** [no secrets; no telemetry without approval].
- **Security:** least-privilege permissions, exported components, network security config, secrets handling; audit with `android-permissions-security`.
- **Accessibility/adaptive:** edge-to-edge, insets, window size classes, TalkBack semantics, reduced motion.
- **Performance:** frame budget, Compose stability, lazy lists, image loading, baseline/profile; see `compose-performance` and `android-profiler`.
- **Testing strategy:** unit (JVM), Compose UI/component tests, screenshot tests where feasible, `connectedDebugAndroidTest`, Maestro E2E, lint.

## 7. Quality attributes and risks
| Risk / decision | Impact | Mitigation | ADR link |
|---|---|---|---|
| [risk] | [impact] | [mitigation] | [ADR-0001] |

## 8. Related documents
- Spec: `docs/SPEC.md`
- Design: `docs/DESIGN.md`
- Codebase map: `docs/CODEBASE_MAP.md`
- Workflow: `docs/WORKFLOW.md`
- ADRs: `docs/adr/`
