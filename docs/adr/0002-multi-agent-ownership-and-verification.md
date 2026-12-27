# ADR-0002: Multi-agent ownership and truthful verification gates

- **Status:** Accepted (template baseline for Time2Comeback)
- **Date:** 2026-12-27
- **Deciders:** user, OpenCode `architect`
- **Related:** `AGENTS.md`, `docs/WORKFLOW.md`, `docs/QUALITY_GATES.md`, `.agents/skills/task-handoff/SKILL.md`, `.agents/skills/test-gate/SKILL.md`

## Context

A single agent implementing and approving its own Android work can hide regressions, skip tests or derive UI claims from code reading. The environment may also lack a JDK, Android SDK, Gradle wrapper or connected device, so fabricated "passed" results are a real risk. Multiple agents sharing one workspace can overwrite each other's edits unless ownership is explicit.

## Decision

1. **Exclusive ownership:** OpenCode `architect` owns `docs/**` + task definitions in `tasks/**`; Codex `android-developer` owns application source, resources, tests and Gradle files; Antigravity `qa` owns `qa/**` and only the QA Result section/status fields of the reviewed task. One owner per task; nobody edits another owner's evidence.
2. **Independent review:** every task has one owner and a different reviewer; the implementer is never the sole reviewer. User approval is required before any merge; agents never merge, force-push or discard uncommitted user changes.
3. **Task lifecycle:** `draft` → `approved` → `implementing` → `ready-for-qa` → `qa-failed` → `fixing` → `ready-for-qa` (retest) → `qa-passed` → `docs-updated` → `awaiting-user-merge` → `merged`. Transitions and evidence live in the task file and `docs/STATE.md`, not only in chat.
4. **Branches/worktrees:** one task per branch `task/TASK-<NNN>-<slug>` and optional worktree `../worktrees/TASK-<NNN>-<slug>`. Start from a clean tree via `scripts/start-task.sh`; never carry unrelated changes into a task branch.
5. **Committed handoffs:** task definitions, implementation/verification notes, QA reports (`qa/QA_REPORT_TASK-<NNN>.md`) and architecture updates are committed on the task branch. The implementer neither defines nor waives QA criteria.
6. **Truthful gates:** verification runs only real commands via `scripts/quality-gate.sh`, `scripts/verify.sh`, `scripts/check-dependencies.sh`, `scripts/secret-scan.sh` and `scripts/device-gate.sh --allow-device`. Results are recorded as `PASS`, `FAIL`, `NOT VERIFIED` or `NOT INSPECTED`. Missing tools/devices yield `NOT VERIFIED` / `NOT INSPECTED`; they are never a pass. Tests must never be disabled, skipped or weakened to get green.
7. **Approval boundaries:** adding dependencies, installing packages/tools, changing permissions/signing/network security, enabling telemetry or accessing devices requires explicit user approval.

## Consequences

- **Positive:** independent QA, honest status reporting, reproducible evidence, auditable handoffs and clear ownership during parallel work.
- **Negative / trade-offs:** more process overhead than a single agent; small tasks require committed notes; branch/worktree discipline is required.
- **Risks / follow-ups:** agents may drift if ownership is ignored — clean-tree checks, task states, gate scripts, `docs/STATE.md` and user review keep it enforced. Missing tooling blocks real Android verification until the user approves installation.
- **Verification:** run `python3 scripts/validate-skills.py`, `scripts/check-tooling.sh` and the relevant gates; record exact commands/results in the task and `docs/STATE.md`.
