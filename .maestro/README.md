# .maestro — End-to-End UI Flow Templates

Maestro drives real Android devices/emulators through user journeys. Nothing here runs without a
connected, user-authorized device and the `maestro` CLI installed (check with `command -v maestro`).

## Setup (only after the user approves device use and tooling)
1. Replace `com.example.app` in flows with the app's `applicationId`.
2. Ensure the debug/release APK is already installed on the device (`adb devices -l` shows `device`).
3. Add/keep stable test tags or accessibility labels in Compose UI; prefer visible text or testTags.
4. Run flows explicitly:
   ```sh
   scripts/device-gate.sh --allow-device          # verifies prerequisites and runs flows
   maestro test .maestro/flows                    # direct run
   ```
5. Never bypass the `--allow-device` flag for automated runs; only test on devices the user authorized.

## Flow conventions
- One journey per file: `<journey>.yaml` (e.g. `smoke.yaml`, `login.yaml`, `checkout.yaml`).
- Assert visible results for loading/empty/error/success states covered by the task.
- Capture screenshots with `takeScreenshot:` and copy only approved, non-sensitive evidence
  into `qa/artifacts/TASK-<NNN>/` (never include secrets or personal data).
- If no device/emulator exists, `scripts/device-gate.sh` reports `NOT VERIFIED`; QA marks device rows
  `NOT INSPECTED`.

Example file:
- `.maestro/flows/smoke.yaml.template` — copy to `.maestro/flows/smoke.yaml` and set your appId and real selectors.
