# Quality & Security Gates

These are enforceable checks with truthful reporting. Nothing here authorizes installing tools, enabling telemetry, accessing a device or merging code without the user's approval. Missing tooling is reported as `NOT VERIFIED`, never as passing.

## 1. Gate matrix

| # | Gate | Enforced by | Pass criterion | When tooling/config is missing |
|---|---|---|---|---|
| 1 | Compilation | `scripts/verify.sh` → `./gradlew assembleDebug` | Exit 0, APK/artifacts produced | `NOT VERIFIED` (exit 2) |
| 2 | Unit tests | `scripts/verify.sh` → `./gradlew testDebugUnitTest` | At least one test source exists; all tests pass with a real test report | `NOT VERIFIED` (exit 2) |
| 3 | Android lint | `scripts/verify.sh` → `./gradlew lintDebug` | Exit 0; lint report has no new errors; baseline changes justified | `NOT VERIFIED` (exit 2) |
| 4 | Code formatting / static analysis | `scripts/verify.sh` → `scripts/gate_format.sh` detects a `ktlintCheck`/`spotlessCheck`/`detekt` task (or `FORMAT_TASK`) | Configured task exits 0 | `NOT VERIFIED` if Gradle/JDK missing; `NOT CONFIGURED` (exit 2, never a pass) when no format/static task is detected. `verify.sh` surfaces that as an advisory exit-2 `NOT CONFIGURED` if compile/unit/lint passed, or blocking `FAIL` when `VERIFY_REQUIRE_FORMAT=1` |
| 5 | Dependency verification | `scripts/check-dependencies.sh` | `gradle/libs.versions.toml` has no dynamic versions (`+`, `SNAPSHOT`, `latest.*`, bracket ranges) and `gradle/verification-metadata.xml` exists; `./gradlew dependencies` passes under Gradle dependency verification | `NOT VERIFIED` (exit 2; missing catalog/metadata/tooling) |
| 6 | Secret scanning | `scripts/secret-scan.sh` (built-in pattern scanner; works without the Android toolchain) | Exit 0; no secret patterns or sensitive files (`.env`, keystores, `keystore.properties`) in scanned sources/working tree | `NOT VERIFIED` only if `python3` is missing |
| 7 | Accessibility | Antigravity `ui-qa-gate` + optional `scripts/gate_a11y.sh --allow-device` (`connectedDebugAndroidTest`) | Rendered screens pass contrast, 48dp targets, semantics/TalkBack, font scale 200%, RTL, reduced motion; otherwise `NOT INSPECTED` | `NOT INSPECTED` (documented) / `NOT VERIFIED` |
| 8 | Performance | Antigravity with `android-profiler` / `compose-performance` + optional `scripts/gate_perf.sh --allow-device` (Macrobenchmark connected task) | No verified jank/ANR blocker on target journeys; measurements recorded with device/build context | `NOT INSPECTED` / `NOT VERIFIED` |
| 9 | UI regression | Antigravity + optional `scripts/gate_ui.sh` (Roborazzi/Paparazzi/Compose screenshot verify task) | Reference journeys verified light/dark, compact/expanded; screenshot diffs reviewed where available | `NOT INSPECTED` / `NOT VERIFIED` |
| 10 | End-to-end tests | `scripts/device-gate.sh --allow-device` (alias `scripts/gate_e2e.sh`): Maestro flows when installed and configured, connected instrumentation (`connectedDebugAndroidTest`) when `androidTest` sources exist | Every configured E2E mechanism passes on an authorized device/emulator; evidence attached to QA report | `NOT VERIFIED` (exit 2; no device/mechanism/tool) |

## 2. Commands

```sh
# 0. What tooling actually exists (read-only inventory; exit 0 even when tools are missing)
scripts/check-tooling.sh

# 1. Gradle compile + unit tests + lint (+ format task when detected/configured)
scripts/verify.sh

# 2. Static quality & security gate (secret scan + dependency check + verify.sh, with summary)
scripts/quality-gate.sh

# 3. Device / emulator / E2E gate (explicit opt-in; requires adb + authorized device)
scripts/device-gate.sh --allow-device

# 4. Optional on-device gates (explicit opt-in; require a real device/emulator)
scripts/gate_a11y.sh --allow-device      # connected instrumentation when androidTest exists
scripts/gate_perf.sh --allow-device      # Macrobenchmark connected task when configured
scripts/gate_ui.sh                       # screenshot regression task when configured (no device)
scripts/check-dependencies.sh            # pinned catalog + verification metadata + Gradle deps
scripts/secret-scan.sh                   # built-in secret scan

# 5. Validate the 7 project skills + agent/config frontmatter
scripts/validate-skills.py
```

Exit codes follow one convention: `0` = PASS/executed, `1` = FAIL, `2` = NOT VERIFIED/NOT CONFIGURED (never treated as pass). Each gate prints `RESULT: ...`.

Environment overrides:
- `GRADLE_TASKS="assembleDebug testDebugUnitTest lintDebug"` — replace the default verify gates with these Gradle tasks (each must pass; format auto-detection is skipped).
- `FORMAT_TASK=<task>` — explicitly select the formatting/static-analysis Gradle task.
- `VERIFY_REQUIRE_FORMAT=1` — treat a missing format/static-analysis task (`NOT CONFIGURED`) as a blocking `FAIL` (exit 1) instead of an advisory exit-2 finding.
- `VERIFY_LOGS=.verify-logs` — directory for raw gate logs (already git-ignored).
- `VERIFY_TIMEOUT_SECONDS=1800` — per-command timeout where `timeout` exists.
- `GRADLE_CMD="/path/to/gradlew --offline"` — alternate Gradle command (default: project's `./gradlew`).
- `MAESTRO_FLOW=.maestro/flows/smoke.yaml` — run one specific Maestro flow instead of the whole flow directory.
- `A11Y_GATE=1` / `PERF_GATE=1` — run the optional a11y/perf gates during `device-gate.sh` (or `--a11y` / `--perf`); a connected instrumentation task is not executed twice when the accessibility gate owns it.
- `E2E_TASK=connectedDebugAndroidTest`, `LINT_TASK=lintDebug`, `UNIT_TEST_TASK=testDebugUnitTest` — override individual default Gradle task names.

## 3. Gradle expectations for a real Android project

The template intentionally ships no fake Gradle project. When the app exists it must have:
- executable `./gradlew` and `gradle/wrapper/gradle-wrapper.properties`;
- `gradle/libs.versions.toml` with pinned versions (no unexplained dynamic versions);
- `./gradlew assembleDebug`, `./gradlew testDebugUnitTest`, `./gradlew lintDebug` working;
- unit test sources under `*/src/test` (otherwise unit verification is honestly `NOT VERIFIED`);
- ideally `ktlintCheck`/`spotlessCheck` and dependency verification metadata committed.

Recommended enabling commands (run by the developer after the user approves tooling/dependencies):
- Gradle dependency verification: `./gradlew --write-verification-metadata sha256 help` (review the generated `gradle/verification-metadata.xml` before committing).
- Secret scanning: the built-in `scripts/secret-scan.sh` needs no extra package. Additional external scanners (e.g., `gitleaks`) are not invoked automatically and would require user approval to install and wire in.

## 4. Evidence rules (anti-fake-green)

- Raw logs go to `.verify-logs/` and are never committed. The task file and `docs/STATE.md` record the exact command, date/time, build variant, device/API (if any) and result.
- A command that did not run is `NOT VERIFIED`, not `PASS`. A check that requires a device with no device is `NOT INSPECTED`/`NOT VERIFIED`.
- Unit tests passing do not prove rendered UI works. Build green does not prove frames rendered correctly.
- Never weaken/disable tests, add blanket lint baselines, silence security findings or hardcode outputs to pass a gate. Fix or report.
- `scripts/check-tooling.sh` is an inventory, not a verification pass; missing tools are listed as missing.
- If a gate fails because of a real defect, the task stays `qa-failed`/`fixing`; do not proceed to merge.
- Dependency additions, version bumps, signing/network-security changes, telemetry and device access require explicit user approval before implementation.

## 5. CI (optional, not configured)

No CI workflow is configured by this template. If GitHub Actions is later enabled, run `scripts/quality-gate.sh` in CI on Linux with JDK/Android SDK installed; device/QA gates remain local/emulator-based unless a device farm is explicitly approved. Do not enable external services or telemetry without user approval.
