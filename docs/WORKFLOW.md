# Workflow — Multi-Agent Android Delivery

This document is the coordination contract referenced by `AGENTS.md`. It implements the OpenCode → Codex → Antigravity → Codex → OpenCode → User loop with committed handoffs and safe Git usage.

## 1. Roles (RACI)

| Activity | OpenCode `architect` | Codex `android-developer` | Antigravity `qa` | User |
|---|---|---|---|---|
| Requirements interview / clarification | **R/A** | C | C | C (answers) |
| Specification & acceptance criteria | **R/A** | C | C | I |
| Architecture, module plan, DB/API contracts, ADRs | **R/A** | C | C | I |
| Task breakdown & handoff | **R/A** | I | I | I |
| Branch/worktree setup | — | **R** | — | — |
| Kotlin/Compose implementation, tests, bug fixes | — | **R/A** | I | I |
| Gradle compile/test/lint verification | — | **R/A** | C | I |
| Commit on task branch | C | **R/A** | — | I |
| Rendered UI/UX/accessibility/device QA report | C | C | **R/A** | I |
| QA issue fixes & retest | C | **R** (fix) | **A** (retest) | I |
| Architecture review & doc update | **R/A** | C | C | I |
| Final approval and merge | — | — | — | **R/A** |
| Dependency/package/permission/telemetry approval | — | asks | asks | **A** |

`R` responsible, `A` accountable/approver, `C` consulted, `I` informed.

## 2. End-to-end loop

```text
1. OpenCode: Requirements → Research → Architecture → Task creation
   - interview/analyse requirements; inspect repo with codebase-map
   - update docs/SPEC.md, ARCHITECTURE.md, DESIGN.md, CODEBASE_MAP.md, ADRs
   - create tasks/TASK-NNN-*.md with acceptance criteria + verification plan
   - hand off task (status: approved; owner: android-developer)

2. Codex: Task implementation → Unit tests → Debugging → Git commit
   - read AGENTS.md, docs, task, skills; check git status; create branch/worktree
   - reuse-before-create; implement thin slices; write tests
   - run scripts/verify.sh / quality-gate.sh; fix real failures
   - commit; update task status ready-for-qa; record commands/results

3. Antigravity: Visual inspection → Device testing → QA report
   - read spec/design/task/diff; load adaptive, edge-to-edge, animations, testing,
     focus, profiler, ANR, rust-glass, taste, universal-ui-ux skills
   - inspect rendered screens, journeys, light/dark, font scale, accessibility,
     adaptive layouts, motion, insets; capture evidence where tooling exists
   - write qa/QA_REPORT_TASK-<NNN>.md with PASS/FAIL/NOT INSPECTED and severity
   - status: qa-passed (no blockers) or qa-failed (bugs listed)

4. Codex: Fix QA issues → Retest → New commit
   - fix each blocker/high finding; add regression test where possible
   - rerun gates; commit; hand back to Antigravity for retest
   - status: ready-for-qa (retest)

5. OpenCode: Architecture review → Documentation update
   - verify implementation matches architecture/design/ADRs
   - update CODEBASE_MAP.md, ARCHITECTURE.md, DESIGN.md, STATE.md, ADR if needed
   - status: docs-updated; summary of residual risks

6. User: Final approval and merge
   - reviews QA + gates + commits; merges task branch; no agent merges automatically
```

## 3. Task lifecycle state machine

```text
draft → approved → implementing → ready-for-qa
ready-for-qa → qa-failed → fixing → ready-for-qa (retest)
ready-for-qa → qa-passed → docs-updated → awaiting-user-merge → merged
```

- `draft`/`approved`: Architect owns requirements, acceptance criteria and verification plan.
- `implementing`/`fixing`/`ready-for-qa`: Codex owns code, tests, real gate results and commits.
- `qa-failed`/`qa-passed`: Antigravity owns rendered/device QA, the QA report and QA status fields.
- `docs-updated`: Architect syncs `docs/STATE.md`, `docs/CODEBASE_MAP.md`, architecture/design/ADRs
  with verified results and records residual risks.
- `awaiting-user-merge`/`merged`: only the user approves and merges; agents never merge.
- A task can move back to `draft`/`approved` when QA or implementation reveals a spec/architecture gap; the architect records why.
- Only one task may be `implementing`/`fixing` for the same files at a time.
- Parallel tasks are allowed only with **disjoint file ownership** or separate branches/worktrees.

## 4. Ownership and conflict avoidance

- One clear owner per task: `architect`, `android-developer` or `qa`. Owners are recorded in the task file and `docs/STATE.md`.
- Before editing, check `git status --short` and `docs/STATE.md` for in-flight work. Never overwrite uncommitted user changes.
- Contract files have exclusive editors: `docs/**` + `tasks/**` = OpenCode; app source/tests/Gradle = Codex; `qa/**` = Antigravity.
- Never edit another agent's report to change its conclusions; add an addendum or issue your own report.
- If two tasks touch shared files (theme, navigation graph, DI module, Gradle catalog), sequence them; do not run them concurrently.

## 5. Git branching and worktrees

| Action | Rule |
|---|---|
| Branch naming | `task/<task-id>-<slug>` e.g. `task/TASK-012-glass-player` |
| Default branch | `main` (or repository default); never commit task work directly to it |
| Worktree (recommended for parallel tasks) | `git worktree add ../worktrees/<task-id> -b task/<task-id>-<slug>` |
| Creating a branch | Require a clean working tree; never carry unrelated changes into a task branch |
| Commits | Small, reviewable, one logical step; message `<type>(TASK-<NNN>): <imperative summary>` (e.g., `feat(TASK-007): add profile screen`) |
| Merge | **Only the user merges** after review and gates; agents never merge/push/force-push |
| Uncommitted user changes | Never stash, discard, reset or commit them without explicit permission |
| Handoffs | Committed in `docs/`, `tasks/`, `qa/` — not chat-only |

Helper: `scripts/start-task.sh <task-id> <slug> [--worktree]` checks for a clean tree and creates the branch/worktree. It never merges. Example:

```sh
scripts/start-task.sh TASK-012 glass-player --worktree
```

## 6. Handoff contracts

Each transition must satisfy its exit gate before the next owner starts.

### Architect → Codex (`approved` → `implementing`)
Task file contains: objective, context files/symbols, scope/non-goals, acceptance criteria, design/architecture links, data/API contracts, verification commands, required tests, security/permission notes, out-of-scope, owner, dependencies, open risks. No unresolved blocker questions.

### Codex → Antigravity (`implementing` → `ready-for-qa`)
Task branch/commit(s) identified; changed files list; commands executed with results (`scripts/quality-gate.sh`, unit tests); what to inspect on device (screens, routes, journeys, states, themes, font scale, edge-to-edge, reduced motion); known limitations; screenshots only if actually captured.

### Antigravity → Codex (`qa-failed`)
QA report in `qa/` with environment/evidence header, test matrix, severity-tagged findings (blocker/high/medium/low) with route, steps, expected vs actual, evidence, owner suggestion, `PASS/FAIL/NOT INSPECTED` ledger. No source edits.

### Codex → Antigravity retest (`ready-for-qa`)
Each finding mapped to fix commit and regression test/evidence; rerun gate results; note anything not fixed with reason.

### Antigravity → OpenCode (`qa-passed`)
Final QA report with verdict; residual/low issues and NOT INSPECTED items listed; docs that should be updated.

### OpenCode → User (`docs-updated` → `awaiting-user-merge`)
Docs match code; `docs/STATE.md` reflects verified status; ADRs recorded; residual risks and manual steps summarized; task set to `awaiting-user-merge`. Only the user merges; agents never merge. After the user merges, the status is recorded as `merged`.

## 7. Failure and escalation rules

- Build/test failure: Codex debugs systematically (`debugging-and-error-recovery`), fixes root cause, reruns. Never skip or weaken failing tests to get green.
- Missing tools/device (e.g., no JDK, ADB or device): mark the gate `NOT VERIFIED` / `NOT INSPECTED`, record the limitation, ask the user before installing packages or accessing devices.
- Requirement/architecture conflict: stop, report to OpenCode architect, update spec/ADR/task; do not silently improvise.
- Design-system conflict: follow `docs/DESIGN.md` and existing tokens; if docs conflict with code, report drift and let architect update docs.
- Repeated QA failure or scope growth: architect re-scopes the task / splits it; avoid patching endlessly.
- Stuck/blocked agent: record blocker and needed decision in `docs/STATE.md`; user decides.

## 8. Coordination queries

OpenCode can read `docs/STATE.md`, `tasks/` and `qa/` to plan. Codex reads the approved task and QA reports before fixing. Antigravity reads the task, diff, docs and evidence before testing. This committed trail is the source of truth; chat messages are not.
