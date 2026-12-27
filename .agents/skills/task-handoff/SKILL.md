---
name: task-handoff
description: >-
  Use for every unit of work in this multi-agent Android project. Defines task IDs and files, states,
  one-owner assignment, branch/worktree conventions, required acceptance criteria and evidence,
  handoffs between OpenCode, Codex and Antigravity, QA fix loops, and merge approval rules.
---

# Task Handoff

One task = one ID, one owner, one branch/worktree, explicit verification evidence, and committed
handoff notes. Chat messages are not handoffs.

## When to use
- OpenCode: creating or revising a task, splitting work, marking scope changes.
- Codex: claiming a task, recording implementation/verification, handing off to QA, closing fixes.
- Antigravity: picking up QA work, recording QA verdicts and returning defects.
- Any agent before starting work, switching branches or touching a worktree.

## Task files
- Path: `tasks/TASK-<NNN>-<slug>.md`, example `tasks/TASK-007-profile-screen.md`.
- Create from `tasks/TASK_TEMPLATE.md`. IDs are unique and never reused.
- Required content: ID; title; owner (`architect` / `android-developer` / `qa`) and reviewer; state;
  priority; branch/worktree; dependencies; context and links to `docs/`; in-scope; out-of-scope;
  reuse check; numbered testable acceptance criteria; verification commands and evidence required;
  security/permission/telemetry impact; implementation log; QA result; follow-ups.
- Task definition sections belong to OpenCode. Codex appends only Implementation / Verification /
  Commits. Antigravity appends only QA Result. Do not rewrite another owner's section.

## States
`draft` → `approved` → `implementing` → `ready-for-qa` → `qa-failed` → `fixing` →
`ready-for-qa` (retest) → `qa-passed` → `docs-updated` → `awaiting-user-merge` → `merged`.
`ready-for-qa` goes directly to `qa-passed` when QA finds no blocker/high issues.
- Only after user approval and merge does the task become `merged`; agents never merge.
- A task that uncovers an unresolvable requirement/architecture gap goes back to `draft`/`approved`
  with a note from the Architect; do not silently improvise.
- Only one agent edits a task file at a time.

## Git protocol
- Check `git status --short` before starting. If unexpected uncommitted changes exist, stop and report;
  never stash/discard/overwrite user changes.
- Branch from the agreed base: `task/TASK-<NNN>-<slug>` (for example `task/TASK-007-profile-screen`).
- Preferred isolated worktree: `git worktree add ../worktrees/TASK-<NNN>-<slug> -b task/TASK-<NNN>-<slug>`
  (helper: `scripts/start-task.sh TASK-<NNN> <slug> --worktree`).
- One agent per worktree at a time. QA reviews the task branch at the recorded commit; QA reports are
  committed by QA on the same branch (or delivered as agreed) without touching app source.
- Commit messages: `<type>(TASK-<NNN>): <imperative summary>` e.g. `feat(TASK-007): add profile screen`.
  Keep commits focused; never commit build output, `.verify-logs/`, secrets or keystores.
- Never merge, rebase shared branches, force-push, push to protected branches or delete branches without
  the user's explicit approval. Only the user merges the approved task branch.

## Handoff sequence
### OpenCode → Codex
- [ ] Acceptance criteria are testable and unambiguous (or open questions resolved/recorded).
- [ ] Affected modules/files/symbols and reusable components identified from the real codebase.
- [ ] Verification commands listed (real ones, e.g. `scripts/verify.sh` plus task-specific Gradle tasks).
- [ ] Out-of-scope, risks, permission/security/telemetry notes stated.
- [ ] Task state `approved` or `implementing` as appropriate and owner set; branch name suggested.

### Codex → Antigravity
- [ ] State `ready-for-qa`; branch + commit hash recorded; files changed listed.
- [ ] Reuse check, implementation notes and deviations from docs recorded.
- [ ] Exact commands run, observed statuses (`PASS`/`FAIL`/`NOT VERIFIED`) and log/report paths recorded.
- [ ] How to launch/navigate changed screens and which states/journeys need visual/device QA.
- [ ] Known limitations (missing tool/device, unverified areas) stated honestly.

### Antigravity → Codex / OpenCode
- [ ] `qa/QA_REPORT_TASK-<NNN>.md` written from `qa/QA_REPORT_TEMPLATE.md` with environment/evidence.
- [ ] Findings have ID, severity, screen/route, expected vs actual, repro steps, evidence path and owner.
- [ ] Matrix distinguishes `PASS`, `FAIL`, `NOT INSPECTED` with reasons.
- [ ] State set `qa-passed` or `qa-failed`; failed items assigned to Codex for fixing.
- [ ] No source/test/Gradle edits by QA.

### Codex fix loop
- [ ] Each failed finding mapped to a fix commit and verification evidence.
- [ ] Regression test added where practical; affected gates re-run; QA asked to retest.
- [ ] Remaining unfixed findings documented with reason and proposed follow-up task.

### Close-out (OpenCode + user)
- [ ] OpenCode updates `docs/STATE.md`, `docs/CODEBASE_MAP.md`, architecture/design/ADRs based on verified
      results; follow-ups created as new tasks.
- [ ] User reviews commits, QA report and gate evidence; approval recorded before merge.

## Anti-patterns
- Editing app source without a task or outside the owner role.
- Reporting "tested" without the command + observed output.
- Mixing two task IDs in one branch/commit; double-owning a worktree.
- QA passing criteria that were not inspected, or marking `NOT VERIFIED` as done.
- Agents merging their own work.
