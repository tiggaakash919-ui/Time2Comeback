# QA — Time2Comeback

Owned by **Antigravity (`qa`)**. This directory holds QA reports and only QA-owned evidence. QA never modifies application source, tests, Gradle files, `docs/` or `tasks/` (except its own QA status/result section and link in the reviewed task).

## Files

- `qa/QA_REPORT_TASK-<NNN>.md` — copy from `QA_REPORT_TEMPLATE.md`, one per task.
- `qa/artifacts/TASK-<NNN>/` — optional screenshots/logs actually captured (never include secrets or personal data).

## Honest verdicts

- `PASS` — observed on rendered app/device/screenshot or a real command.
- `FAIL` — observed defect with reproduction and evidence.
- `NOT INSPECTED` — no rendered app, device/emulator, screenshot or tooling was available. Always state the limitation.
- `NOT VERIFIED` — a required check could not be executed (missing tool, no build, blocked). Never treat as pass.

Unit tests or a green build do not prove rendered UI quality.

## Required report contents

1. Environment truth: device/emulator/adb/maestro/JDK availability, build variant inspected, commit reviewed.
2. Test matrix: light/dark, font scale (incl. 200%), RTL, compact/expanded widths, motion, journeys (success/loading/empty/error).
3. Evidence paths for screenshots/logs/commands actually run.
4. Findings: ID, severity (blocker/high/medium/low), route/screen, steps to reproduce, expected vs actual, evidence path.
5. Acceptance criteria and design checks ledger with `PASS` / `FAIL` / `NOT INSPECTED`.
6. Verdict and next owner (Codex fixes blocker/high; OpenCode updates docs after QA pass).
