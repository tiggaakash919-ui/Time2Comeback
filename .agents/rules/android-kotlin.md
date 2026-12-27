---
trigger: glob
description: "Android/Kotlin conventions for this project: read AGENTS.md and task handoff, reuse components/tokens, verify with real Gradle commands, never fake evidence, never expose secrets."
globs: "*.kt, *.kts, *.gradle, *.gradle.kts, *.toml, settings.gradle*, build.gradle*, AndroidManifest.xml"
---

# Android / Kotlin Project Rules

- Read root `AGENTS.md`, `docs/`, the owned task file in `tasks/` and `.agents/skills/` before touching
  code. Check `git status`; never overwrite uncommitted user changes.
- Ownership: Codex implements app source/tests; OpenCode edits only `docs/**` and task definitions;
  Antigravity edits only `qa/**` + QA fields. One owner per task.
- Before creating a composable, token, state holder, repository or utility, run
  `.agents/skills/reuse-before-create/SKILL.md`; reuse or extend existing code and record the decision.
- Use the Gradle wrapper and pinned versions in `gradle/libs.versions.toml`. Do not add dependencies,
  install packages, change permissions/signing/network security or enable telemetry without user approval.
- Kotlin style: follow `.editorconfig` (4-space indent, LF, max line length 100), idiomatic Kotlin,
  explicit visibility, no wildcard imports. Match surrounding naming/structure.
- Run `scripts/quality-gate.sh` / exact task Gradle tasks and record observed results in the owned
  task file (sections 7–8). Never claim an unexecuted test passed; never skip/disable tests to get green.
- Never edit `docs/**` (OpenCode `architect` updates them from verified results), `qa/**` (Antigravity
  `qa`) or another owner's task sections. Codex owns application source, resources, tests, Gradle files
  and its task evidence/status transitions (`implementing`/`fixing`/`ready-for-qa`).
- Never hardcode API keys, tokens, keystores or secrets. Never print `.env`/secret values.
