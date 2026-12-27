# QA REPORT — TASK-NNN [Title]

- **Reviewer:** Antigravity (`qa`)
- **Date:** YYYY-MM-DD
- **Task:** `tasks/TASK-NNN-<slug>.md`
- **Branch / commit reviewed:** `<branch>` @ `<commit>`
- **QA environment actually available:** [device/emulator model + API level, or NONE; tool availability from `scripts/check-tooling.sh`]
- **App variant / build inspected:** [debug/release, flavor, commit; or NOT INSPECTED with reason]

## 1. Scope reviewed

- Acceptance criteria: [AC-1, AC-2, ...]
- Routes/screens inspected: [list or NONE — rendered QA not possible]
- Out of scope / not inspected:

## 2. Test matrix (actual results)

| Area | Light | Dark | Font 200% | RTL | Compact | Expanded | Evidence |
|---|---|---|---|---|---|---|---|
| [Screen/journey] | NOT INSPECTED | NOT INSPECTED | NOT INSPECTED | NOT INSPECTED | NOT INSPECTED | NOT INSPECTED | [path/command or reason] |
| Accessibility semantics/targets | NOT INSPECTED | — | — | — | — | — | |
| Motion / reduced motion | — | — | — | — | — | — | |
| Crash / ANR logs | NOT INSPECTED | — | — | — | — | — | |
| Visual regression | NOT INSPECTED | NOT INSPECTED | — | — | — | — | |

## 3. Findings

| ID | Severity (blocker/high/medium/low) | Screen/route | Expected vs actual | Steps to reproduce | Evidence | Suggested owner |
|---|---|---|---|---|---|---|
| [QA-001] | | | | | | android-developer / architect |

(If none observed, write "No findings observed within the inspected scope"; do not imply untested areas passed.)

## 4. Acceptance criteria & design ledger

| Item | Result (PASS/FAIL/NOT INSPECTED) | Evidence / reason |
|---|---|---|
| AC-1 | | |
| AC-2 | | |
| AC-3 | | |
| Design tokens / components reuse | | |
| Contrast & typography at 200% | | |
| Touch targets & TalkBack semantics | | |
| Edge-to-edge / adaptive layout | | |
| Motion & performance | | |
| Security/privacy spot checks | | |

## 5. Verdict

- **Verdict:** QA PASSED | QA FAILED | INCOMPLETE — NOT INSPECTED
- **Limitations:** [e.g., no device/emulator/JDK; static review only; no screenshots captured]
- **Next owner / action:** [Codex fix list / Architect docs update / user decision]
- **Retest record:** [date, commit, fixed finding IDs and evidence — append, never rewrite history]
