---
name: codebase-map
description: >-
  Use when onboarding to a repository, before architecture/spec/task work, before adding or refactoring
  a screen/module, or when modules, routes, components, data flow, tests or build config change.
  Produces and maintains docs/CODEBASE_MAP.md from real inspected files, never assumptions.
---

# Codebase Map

## Purpose
Keep `docs/CODEBASE_MAP.md` a reliable, file-path-backed inventory of what exists: modules, screens and
navigation, UI state/data flow, reusable components, design tokens, data/API, tests, build variants and
known gaps. Reverse-engineering the repo should happen once, not in every agent session.

## When to use
- First time an agent works in this repo.
- Before OpenCode writes a spec, architecture plan or tasks for an existing app.
- When Codex adds/renames/removes a module, screen, route, ViewModel, repository, DB entity, API endpoint,
  shared component, token family or test suite.
- When prior map entries may be stale after merges/refactors.

## Inspection procedure (read-only)
1. **Repo + build:** `git rev-parse --short HEAD`, `git status --short`, root files; read
   `settings.gradle.kts`, root and module `build.gradle.kts`, `gradle/libs.versions.toml`.
2. **Modules:** list each module, its namespace/applicationId, plugins, key dependencies and module-to-module
   dependencies. Note flavors/build types and min/target/compile SDK.
3. **Navigation + screens:** find `NavHost`/routes/nav graphs, activities, deep links, top-level
   destinations; list each `@Composable` screen entry and its state source.
4. **State/data flow:** for each feature trace Screen → ViewModel → UiState → repository/use case → data
   source(s) → Room entity/DataStore key/API interface/DTO. Record exact paths and symbols.
5. **Design system:** locate theme/token files, color roles, typography, shapes, shared components,
   drawables/icons, string resources. List reusable components with path + purpose + states supported.
6. **Data and contracts:** Room database/entities/DAOs/migrations, DataStore keys, API interfaces, DTOs,
   mappers, error types, DI modules.
7. **Tests/quality:** test directories and frameworks (JUnit, Turbine, Compose UI test, Robolectric,
   Roborazzi/Paparazzi, androidTest, Maestro flows, Macrobenchmark, lint/format/detekt configs).
8. **Gaps/debt:** missing tests, hardcoded values, duplicated components, stale docs, risky permissions;
   all with evidence paths, no guessing.

Useful commands:
```sh
rg -n "@Composable" --glob '*.kt'
rg -n "NavHost|composable\\(|route" --glob '*.kt'
rg -n "class .*ViewModel|sealed .*UiState|data class .*UiState" --glob '*.kt'
rg -n "interface .*Repository|@Entity|@Dao|@Database|DataStore" --glob '*.kt'
rg -n "MaterialTheme|Color\\(" --glob '*.kt'
find . -path '*src/test*' -name '*.kt' | head -100
find . -path '*src/androidTest*' -name '*.kt' | head -100
```

## Map sections (in docs/CODEBASE_MAP.md)
- Snapshot: inspection date, commit, inspected modules, commands used.
- Module/build table; navigation graph table; feature data-flow table; reusable component inventory;
  token inventory; data/API inventory; tests & tooling inventory; gaps and follow-ups.

## Rules
- Every row cites real paths and symbols; remove stale entries; mark uncertain items `UNVERIFIED`.
- Distinguish existing implementation from proposed design (proposals belong in ARCHITECTURE/SPEC).
- Keep concise (target under ~250 lines); link to code instead of pasting it.
- Update the map in the same task/PR when the mapped structure changes; OpenCode owns the file.

## Done when
A new agent can pick a task using only `AGENTS.md`, `docs/`, and the map, and find the right modules,
files, reusable components and tests without exploratory guessing.
