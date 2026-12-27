# CODEBASE_MAP — Time2Comeback

> Owned by OpenCode `architect`; maintained per `.agents/skills/codebase-map/SKILL.md`.
> **Status:** not yet populated — this is a template. Replace placeholders with verified paths after inspecting the repository. Do not record secrets or credentials.

- **Last inspected:** YYYY-MM-DD (never while placeholders remain)
- **Commit inspected:** `<git rev-parse --short HEAD>`
- **Inspection commands used:** `<rg/git/find commands actually run>`

## 1. Modules and packages

| Module / package | Path | Purpose | Key dependencies | Public entry points |
|---|---|---|---|---|
| [e.g., `:app`] | [path] | | | |

## 2. Screens, navigation and state flow

| Screen | Route / destination | Composable / entry | State holder / ViewModel | UiState / events | Data/repository | Notes |
|---|---|---|---|---|---|---|
| | | | | | | |

## 3. Design tokens and reusable inventory

| Item | Path / symbol | Reuse guidance |
|---|---|---|
| Theme / color roles | | |
| Typography | | |
| Shape / spacing / elevation | | |
| Shared components | | |
| Drawables / icons / strings | | |

## 4. Data, persistence and APIs

| Area | Path / symbol | Notes (DB version, DataStore keys, endpoints, migrations) |
|---|---|---|
| Room | | |
| DataStore | | |
| Network/API/DTO | | |
| Repositories / mappers | | |

## 5. Build configuration and variants

- Gradle wrapper version / AGP / Kotlin / Compose BOM (from `gradle/libs.versions.toml` and wrapper):
- Flavors / build types / minSdk / targetSdk / compileSdk:
- Dependency verification or lockfiles:
- Lint / format / static analysis tasks:

## 6. Tests and QA assets

- Unit tests (paths, frameworks):
- Compose UI / screenshot tests:
- Instrumented tests (`androidTest`) and device requirements:
- Maestro flows (`.maestro/flows/`):
- Known untested areas:

## 7. Known gaps and reuse candidates

| Gap / risk | Evidence path | Suggested follow-up task |
|---|---|---|
| Not inspected yet | — | Run `codebase-map` skill on the real project |
