# Time2Comeback — Multi-Agent Android Project

A native Android project scaffolded from the reusable multi-agent template on 2026-12-27, where:

| Tool | Role |
|---|---|
| **OpenCode** (`architect`) | Requirements, research, architecture, ADRs, task breakdown — no application source edits |
| **Codex** (`android-developer`) | Kotlin / Jetpack Compose / Material 3 implementation, tests, Gradle verification, fixes, commits |
| **Antigravity / `agy`** (`qa`) | Rendered UI/UX review, accessibility, adaptive/edge-to-edge, motion, performance/ANR and device QA — no source edits |
| **User** | Approves scope, risky actions and merges |

The project-level contract is `AGENTS.md`; specs and architecture live in `docs/`, task handoffs in `tasks/` and QA evidence in `qa/`. Global agent configuration lives in `~/.config/opencode/`, `~/.codex/`, `~/.gemini/config/` and shared skills in `~/.agents/skills/`.

## Reuse the template

```sh
# Safe copy: excludes .git; initializes a fresh repository
~/projects/android-project-template/scripts/new-project.sh ~/projects/another-new-app
cd ~/projects/another-new-app
```

Or merge the template's `AGENTS.md`, `docs/`, `tasks/`, `qa/`, `.agents/`, `scripts/` and `.maestro/` into an existing Android repository; do not overwrite existing app code or Gradle files.

## Structure

```text
.editorconfig              Formatting defaults (4-space Kotlin/Gradle style, 100-col Kotlin)
AGENTS.md                  Project operating manual for every agent
.agents/
  skills/                  7 project skills (reuse, architecture, design, handoff, gates, map)
  rules/                   Workspace rules (Antigravity/agy + shared reading)
  agents/qa/agent.md       Antigravity workspace QA agent (trusted workspaces)
.opencode/agents/architect.md
.codex/config.toml         Project config (loaded by Codex in trusted projects)
.codex/agents/android-developer.toml
docs/
  SPEC.md ARCHITECTURE.md DESIGN.md CODEBASE_MAP.md STATE.md
  WORKFLOW.md QUALITY_GATES.md
  adr/                     Architecture Decision Records
tasks/                     One task file per unit of work; one owner per task
qa/                        QA reports from Antigravity only
scripts/                   Executable gates and helpers
.maestro/                  Maestro E2E flow templates
```

## Workflow in one glance

```text
OpenCode architect : requirements → research → docs/SPEC + ARCHITECTURE + DESIGN → tasks/TASK-xxx
Codex developer    : task branch → implement + tests → scripts/verify.sh → commit → handoff
Antigravity QA     : rendered UI/device checks → qa/QA_REPORT_TASK-NNN.md → bugs → Codex fixes → retest
OpenCode architect : review architecture/docs/STATE → docs update
User               : final approval + merge
```

A feature implementer is never its only reviewer. No agent merges without explicit user approval.

## Read this first

1. `AGENTS.md` — ownership, rules and definition of done.
2. `docs/WORKFLOW.md` — task lifecycle, branches/worktrees and handoffs.
3. `docs/QUALITY_GATES.md` — compile, tests, lint, formatting, dependency verification, secrets, accessibility, performance, UI regression, E2E.
4. `docs/STATE.md` — update it after every verified step.

## Honest status

The project files are valid scaffolds, but **no Android app, Gradle project, JDK, Android SDK or device has been verified yet**. `scripts/verify.sh` and `scripts/device-gate.sh` report `NOT VERIFIED` / fail until this project adds a real Gradle wrapper and tooling. See `~/projects/android-dev-environment/` for environment verification and tooling status.
