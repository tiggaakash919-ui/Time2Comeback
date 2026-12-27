# Tasks — Time2Comeback

One file per task: `tasks/TASK-<NNN>-<slug>.md`, copied from `TASK_TEMPLATE.md`. The OpenCode architect owns task definitions; Codex and Antigravity update only the sections assigned to them. See `docs/WORKFLOW.md` and `.agents/skills/task-handoff/SKILL.md`.

## Status state machine

`draft` → `approved` → `implementing` → `ready-for-qa` → `qa-failed` → `fixing` → `ready-for-qa` (retest) → `qa-passed` → `docs-updated` → `awaiting-user-merge` → `merged`

`ready-for-qa` also transitions directly to `qa-passed` when QA finds no blocker/high issues (or the user explicitly accepts residuals).

| Status | Owner | Exit condition |
|---|---|---|
| `draft` | Architect | Clarifying requirements/architecture |
| `approved` | Architect | Acceptance criteria + verification commands complete; no blocking questions |
| `implementing` | Codex | Task branch checked out by Codex; implementation in progress |
| `ready-for-qa` | Codex | Code, tests, real gate results and commit(s) recorded; QA instructions included |
| `qa-failed` | Antigravity | QA report lists blocker/high findings with repro/evidence |
| `fixing` | Codex | Fixes + regression tests in progress for QA findings |
| `qa-passed` | Antigravity | No blocker/high findings (or explicitly user-accepted residuals); QA report linked |
| `docs-updated` | Architect | Docs/STATE/CODEBASE_MAP updated; residual risks listed; ready for user decision |
| `awaiting-user-merge` | User | Architect requested review/approval; no agent may merge |
| `merged` | User | User approved and merged; agents never merge |

## Naming and branches

- Task file: `tasks/TASK-012-glass-player.md` → branch `task/TASK-012-glass-player`
- Worktree (optional): `../worktrees/TASK-012-glass-player` via `scripts/start-task.sh TASK-012 glass-player --worktree`
- QA report: `qa/QA_REPORT_TASK-012.md`
- Commit prefix: `<type>(TASK-NNN): <imperative summary>` (example `feat(TASK-012): add glass player`)

## One-owner rules

- Only the architect edits requirements, acceptance criteria and scope.
- Only Codex edits implementation code, tests, Gradle files and commits on the task branch (plus its own log sections and status transitions `implementing`/`fixing`/`ready-for-qa`).
- Only Antigravity writes `qa/**` and its QA findings/status (`qa-failed`/`qa-passed`).
- Never edit another agent's evidence; append an addendum instead.
- Never edit the same task/worktree concurrently; check `git status` and `docs/STATE.md` first.

## Verification notes

Every task records exact commands and observed statuses (`PASS`/`FAIL`/`NOT VERIFIED`); missing tools/devices are recorded honestly, never assumed to pass.
