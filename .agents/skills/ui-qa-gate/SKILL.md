---
name: ui-qa-gate
description: >-
  Use when Antigravity (QA) reviews rendered Android UI/UX and device behavior, or when any agent
  prepares for QA handoff. Covers evidence-based review against SPEC/DESIGN, light/dark, font scale,
  RTL, contrast, 48dp targets, TalkBack semantics, adaptive/edge-to-edge layouts, motion, screenshots,
  crash/ANR checks, QA report format and PASS/FAIL/NOT INSPECTED verdicts without editing app source.
---

# UI QA Gate

QA is independent, evidence-based and read-only on source. Inspect the rendered app where an authorized
device/emulator exists; elsewhere state limitations and record `NOT INSPECTED`.

## Preconditions
1. Read `AGENTS.md`, `docs/SPEC.md`, `docs/DESIGN.md`, `docs/ARCHITECTURE.md`, `docs/STATE.md`, the task
   handoff and the branch diff (`git diff <base>...HEAD`).
2. Load skills: this project's `task-handoff`, `test-gate`, `design-system-rules`, `reuse-before-create`
   plus globally installed Android skills (e.g. `adaptive`, `edge-to-edge`, `compose-ui-testing-patterns`,
   `compose-animations`, `compose-focus-navigation`, `android-cli`, `android-profiler`,
   `anr-audit-and-fix`, `rust-glass-android-adaptation`, `taste-android-adaptation`,
   `design-taste-frontend`, `universal-ui-ux-engineering`, `gradle-run`).
3. Establish environment truth before claiming rendered results:
   ```sh
   command -v adb maestro java gradle
   adb devices -l
   ```
   A device must be authorized and in `device` state. Only access devices the user has authorized.

## Review matrix (record actual environment values)
| Dimension | To verify |
|---|---|
| Theme | Light and dark; dynamic color if enabled |
| Font scale | 100% and 200% (device setting or Compose fontScale test); restore settings afterwards |
| Window | Compact portrait, landscape, medium/expanded or foldable when available |
| Locale | Default + RTL locale/bidi where supported |
| Input | Touch and keyboard/D-pad focus where relevant |
| Motion | Normal and reduced-motion/animation scale if support exists |
| Journeys | Happy path plus loading, empty, error, offline/permission-denied states from SPEC |

Device commands (only when tools/device exist; restore modified settings):
```sh
adb shell settings put system font_scale 2.0      # restore with 1.0
adb shell settings put system user_rotation 1     # landscape; restore 0/auto
mkdir -p qa/artifacts/TASK-<NNN>/screens
adb exec-out screencap -p > qa/artifacts/TASK-<NNN>/screens/TASK-<NNN>-<screen>-<state>-<theme>.png
maestro test .maestro/flows/<flow>.yaml           # if Maestro + flows exist
adb logcat -d -b crash,*:E | tail -200            # crash/ANR evidence
```

## Checks
1. **Spec conformance** — each acceptance criterion has observed behavior/evidence or an explicit gap.
2. **Design system** — tokens only (no raw colors/type/radii), 4dp spacing, type hierarchy, shape and
   elevation, consistent iconography, shared component reuse, `docs/DESIGN.md` synced with any change.
3. **Accessibility** — contrast (body ≥ 4.5:1; large text/UI ≥ 3:1), 48dp touch targets, content
   descriptions, focus order, color not the sole indicator, font scale 200% without clipping/overlap,
   RTL mirroring, reduced motion.
4. **Adaptive + edge-to-edge** — inset handling (status/nav/IME/cutout), window size classes, no clipped
   or unreachable controls.
5. **Motion** — meaningful, interruptible, no blocked input/ANR; note observed jank with evidence.
6. **Performance/crash** — launches and navigates key journeys; crash/ANR logs inspected; benchmark
   results noted if produced; avoid claiming performance without measurements.
7. **Regression** — before/after screenshots compared where baselines exist; state if none exist.

## Findings format
| ID | Severity | Screen/route | Expected | Actual | Repro steps | Evidence | Suggested owner |
|----|----------|--------------|----------|--------|-------------|----------|-----------------|
| QA-1 | blocker/high/medium/low | | | | | qa/artifacts/TASK-<NNN>/... or log excerpt | android-developer / architect |

Never include secrets, tokens or personal data in evidence.

## QA report
Write `qa/QA_REPORT_TASK-<NNN>.md` from `qa/QA_REPORT_TEMPLATE.md`: commit/branch reviewed, environment
tooling reality, matrix actually exercised, findings, criterion ledger (`PASS`/`FAIL`/`NOT INSPECTED`),
limitations and final verdict (`QA PASSED` / `QA FAILED` / `QA INCOMPLETE — NOT VERIFIED`).
Update only the task's QA Result section and QA state fields (`qa-passed` / `qa-failed`).

## Boundaries
- Never modify Codex-owned app source, resources, tests or Gradle; never edit `docs/**` or tasks outside
  QA fields. Report doc drift to OpenCode.
- Report defects; Codex fixes and re-runs gates; QA retests.
- If no device/emulator exists, or builds cannot be produced, mark all rendered checks `NOT INSPECTED`
  and say exactly what is needed. Do not simulate screenshots or verdicts.
