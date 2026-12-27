---
name: test-gate
description: >-
  Use when implementing, fixing, reviewing or closing any Android task that needs verification:
  compilation, unit tests, lint, formatting, dependency verification, secret scanning, accessibility,
  performance, UI regression or E2E. Requires running real commands, recording honest PASS/FAIL/NOT
  VERIFIED results, and never faking or disabling checks when tools or devices are missing.
---

# Test Gate

A gate result is based on an executed command and observed output. Anything not executed is
`NOT VERIFIED` — never a pass.

## When to use
- Codex: after implementing or fixing behavior; before committing/handing off to QA.
- Antigravity: when reviewing whether evidence proves a claim; re-running safe verification if needed.
- OpenCode: when defining verification commands for a task or `docs/STATE.md`.

## Status definitions
- `PASS` — real command executed, exited 0 and exercised the intended check.
- `FAIL` — command executed and reported a failure.
- `NOT VERIFIED` — prerequisite missing (JDK, Gradle wrapper/task, SDK, connected device, Maestro,
  screenshot plugin, benchmark module, test sources) or check not executed. Explain why and who acts.

## Gate scripts in this project
Run from repo root:

```sh
scripts/check-tooling.sh          # read-only: what is actually installed
scripts/verify.sh                 # Gradle compile + unit tests + lint (+ configured format task)
scripts/secret-scan.sh            # static secret scan; works without Android toolchain
scripts/check-dependencies.sh     # pinned versions + dependency verification metadata
scripts/quality-gate.sh           # secret scan + dependency check + verify.sh with summary
scripts/device-gate.sh --allow-device   # explicit opt-in: device/emulator E2E (adb + Maestro/Gradle)
scripts/validate-skills.py        # validate project skills/config (template maintenance)
```

- `scripts/verify.sh` runs `./gradlew assembleDebug`, `./gradlew testDebugUnitTest`, `./gradlew lintDebug`
  (override with `GRADLE_TASKS`, `GRADLE_CMD`, `VERIFY_TIMEOUT_SECONDS`). If `./gradlew`, `java` or a
  required task is missing, it reports `NOT VERIFIED` and exits non-zero.
- Formatting: the script detects `ktlintCheck` / `spotlessCheck` only when Gradle task detection finds
  them; otherwise it prints `NOT VERIFIED: no format check task configured` unless `FORMAT_TASK` is set.
- `scripts/quality-gate.sh` runs static checks even when the Android toolchain is absent.

## Codex workflow
1. Read the task's acceptance criteria and verification requirements.
2. Follow `test-driven-development`: write/adjust tests for changed behavior when practical; unit tests
   for ViewModel/state/data mapping; Compose UI tests for critical UI logic where the project supports it.
3. Iterate with the narrowest Gradle test task. Run `scripts/quality-gate.sh` (or `scripts/verify.sh`)
   for the task gate. Debug failures to root cause (`debugging-and-error-recovery`); never lower
   assertions, skip/ignore tests, add blanket lint suppressions or disable gates to get green.
4. Record exact commands, date, build variant, branch/commit and observed statuses in the task file and
   `docs/STATE.md` handoff notes. Do not paste secrets or huge logs; point to `.verify-logs/` (ignored).
5. Missing tooling or devices: do not install anything without user approval. Record the blocker and the
   exact command that failed/`NOT VERIFIED`; ask the user.

## Antigravity verification
- Check Codex's claimed evidence vs the logs/diff; do not accept an unexecuted claim.
- Independently inspect rendered UI on an authorized device/emulator when available: light/dark, font
  scale, RTL, touch targets, TalkBack semantics, insets, motion, crash/ANR logs. If tooling is missing,
  mark those criteria `NOT INSPECTED` in the QA report.
- A green compile/unit/lint run does not prove rendered UI/accessibility/performance.

## What each gate requires (reality check)
| Gate | Prerequisite |
|---|---|
| secrets | `python3` (scanner script) — no Android toolchain needed |
| compile | JDK + `./gradlew` + Android SDK configured (`ANDROID_HOME`/`local.properties`) |
| unit | JDK + Gradle + test sources |
| lint | JDK + Gradle + Android lint |
| format | JDK + Gradle + ktlint/spotless task |
| deps | Gradle + `gradle/verification-metadata.xml` or lockfile + pinned versions |
| a11y | connected device/emulator + androidTest sources |
| perf | Macrobenchmark module + connected device/emulator |
| UI regression | screenshot test plugin/task (Roborazzi/Paparazzi/Compose) + baselines |
| E2E | device/emulator + Maestro flows or connected androidTest |

## Done when
- Every acceptance criterion has a linked result: command + observed PASS, or explicit `NOT VERIFIED`
  with owner/reason, or `NOT INSPECTED` for rendered criteria.
- No skipped/disabled failing tests; no fabricated evidence; unresolved blockers are visible in the task
  and `docs/STATE.md`.
