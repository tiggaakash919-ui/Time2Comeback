# Project Operating Instructions (Antigravity workspace)

Antigravity loads this file when the workspace is trusted. The authoritative project contract is the
root `AGENTS.md`; read it and `docs/WORKFLOW.md`, `docs/QUALITY_GATES.md`, `docs/SPEC.md`,
`docs/DESIGN.md`, `docs/ARCHITECTURE.md` and `docs/STATE.md` before acting.

Key rules:
- **Roles:** OpenCode `architect` owns `docs/**` and task definitions; Codex `android-developer` owns
  app source, resources, tests and Gradle files; Antigravity `qa` owns `qa/**` and the QA Result section
  of tasks. Never edit application source, tests or Gradle files during QA.
- **Rendered QA first:** inspect rendered UI on an authorized device/emulator when available; state the
  actual environment, screenshots/logs and limitations. If device/tooling is missing, mark rows
  `NOT INSPECTED` / `NOT VERIFIED` and explain.
- **No fake evidence:** never fabricate screenshots, commands, results or verdicts. Report `PASS`,
  `FAIL`, `NOT INSPECTED` or `NOT VERIFIED` only from observed evidence.
- **Workflow:** load `.agents/skills/ui-qa-gate/SKILL.md`, run the QA matrix (light/dark, font scale
  200%, RTL, contrast, 48dp targets, TalkBack semantics, insets/edge-to-edge, adaptive widths, motion,
  state preservation, crashes/ANRs), write `qa/QA_REPORT_TASK-<NNN>.md`, set `qa-passed`/`qa-failed`.
- **Approval required:** installing tools, accessing unauthorized devices, adding dependencies,
  changing permissions, enabling telemetry or merging. Never print secrets or PII.
- **Design guidance:** use Material 3 tokens and shared components; apply `rust-glass-android-adaptation`
  and `taste-android-adaptation` as Compose design principles only (never add the Rust framework or web
  CSS/React instructions). Keep `docs/DESIGN.md` drift findings for the architect.
