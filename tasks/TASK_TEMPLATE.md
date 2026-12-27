# TASK-NNN — [Title]

- **Status:** draft
- **Owner:** architect | android-developer | qa
- **Priority:** normal
- **Created:** YYYY-MM-DD
- **Last updated:** YYYY-MM-DD
- **Branch:** `task/TASK-NNN-<slug>`
- **Dependencies:** none | TASK-NNN
- **Spec/architecture links:** `docs/SPEC.md#FR-1`, `docs/ARCHITECTURE.md`, `docs/DESIGN.md`, `docs/adr/NNNN-...`

> Architect defines sections 1–6 and approves. Codex fills sections 7–8 and updates status. Antigravity fills section 9 and QA status. Architect updates docs and section 10. Never edit another owner's evidence.

## 1. Objective

[One short paragraph: what user-visible outcome this task delivers and why.]

## 2. Context (verified paths/symbols)

- Relevant existing files: [exact paths/symbols]
- Reusable components/tokens/utilities found (`reuse-before-create`): [paths]
- Constraints/risks: [e.g., API level, migration, permissions, offline behavior]

## 3. Scope

### In scope
- [Specific screens/behaviors/modules]

### Out of scope
- [Explicit exclusions]

## 4. Acceptance criteria (testable)

- [ ] **AC-1:** Given [context], when [action], then [observable outcome].
- [ ] **AC-2:** Given [empty/error/loading/disabled condition], then [defined behavior].
- [ ] **AC-3:** UI states are covered for light/dark, font scale 200%, RTL, 48dp targets, semantics and edge-to-edge insets per `docs/DESIGN.md` (or N/A with reason).

## 5. Architecture / design notes

- Architecture and data flow: [state holder, repository, DB/API changes, ADR link]
- Design tokens/components to use: [exact existing components/tokens; do not hardcode values]
- Security/privacy impact: [permissions, exported components, logging, no secrets]
- Dependencies/tooling changes: [none unless user-approved]

## 6. Verification plan (architect)

| Gate | Command | Required evidence |
|---|---|---|
| Static quality | `scripts/quality-gate.sh` | exact command + observed result + `.verify-logs/` path |
| Compile/unit/lint/format | run by `scripts/verify.sh` | PASS / FAIL / NOT VERIFIED with reason |
| UI/QA | `.agents/skills/ui-qa-gate/SKILL.md` | `qa/QA_REPORT_TASK-NNN.md`; use `NOT INSPECTED` if no device/rendering |
| Device/E2E | `scripts/device-gate.sh --allow-device` (only with user approval) | device/API, flow results, screenshots/logs |

## 7. Implementation notes (Codex)

- Branch/worktree:
- Files changed:
- Reuse check summary:
- Decisions/deviations from docs (if any):

## 8. Verification log (Codex)

| Date | Command actually run | Result (`PASS`/`FAIL`/`NOT VERIFIED`) | Evidence/log path / notes |
|---|---|---|---|
| | | | |

- Commits:
- What Antigravity should inspect (routes, screens, states, journey steps, test data — no secrets):
- Known limitations (e.g., no device/JDK):

## 9. QA result (Antigravity)

- QA report: `qa/QA_REPORT_TASK-NNN.md`
- Verdict: [QA PASSED | QA FAILED | INCOMPLETE — NOT INSPECTED]
- Blockers/high findings: [IDs or none]
- Retest evidence: [links/commits or pending]
- Residual risks / limitations:

## 10. Closure (Architect)

- Docs updated: `docs/STATE.md`, `docs/CODEBASE_MAP.md`, `docs/ARCHITECTURE.md`, `docs/DESIGN.md`, ADR:
- Follow-up tasks: [TASK-NNN or none]
- User approval / merge: [date, commit — agents never merge]
