# ADR-0003: Native Kotlin/Compose stack with principle-only design adaptations

- **Status:** Accepted (template baseline for Time2Comeback)
- **Date:** 2026-12-27
- **Deciders:** User (acceptance), OpenCode `architect` (proposal)
- **Related:** `docs/DESIGN.md`, `docs/ARCHITECTURE.md`, `.agents/skills/design-system-rules/SKILL.md`,
  shared skills `rust-glass-android-adaptation`, `taste-android-adaptation`, `design-taste-frontend`

## Context

New Android projects in this environment should use a consistent modern native stack and a
distinctive, non-generic UI direction. Two external design references exist:

- `rust-glass` is a Rust desktop GUI framework (MIT/Apache-2.0). Its liquid-glass materials, depth,
  highlight treatment, spring press feedback and quality/accessibility ideas are useful, but its
  crates and desktop APIs are not an Android library and cannot be integrated into a Kotlin/Compose app.
- Taste Skill (`design-taste-frontend`, v2.6, MIT) is an official web/frontend design skill. Its art
  direction, hierarchy, typography, spacing rhythm and copy principles are valuable; its React/CSS/
  browser-check instructions do not apply to Android and must not be forced into Android work.

## Options considered

1. **Integrate the Rust framework or port web/CSS instructions** — rejected: unsupported on Android,
   adds non-Android artifacts, dependencies and unmeasurable visual risk.
2. **Ignore external design guidance** — rejected: loses art direction, material craft and motion
   discipline that make the UI distinctive.
3. **Adapt principles into native Compose/Material 3 with project tokens** — chosen.

## Decision

1. **Stack:** native Kotlin + Jetpack Compose + Material 3, versions from the project's Gradle
   wrapper and `gradle/libs.versions.toml`; no web UI runtime or Rust dependency is added.
2. **Rust Glass:** used only through the local adaptation skill `rust-glass-android-adaptation` for
   Compose/Material 3 visual and interaction principles: translucent/layered surfaces, hairline
   highlights, spring press feedback and depth. Blur/refraction is limited to documented Android/
   Compose APIs where supported and measured; tonal/translucent/border fallbacks are the baseline.
   Never add `rust-glass` crates, Rust tooling or desktop APIs to the app.
3. **Design taste:** official `design-taste-frontend` stays installed and unmodified for intent.
   Android decisions follow `taste-android-adaptation` and `docs/DESIGN.md`; no React, CSS, DOM or
   browser-only verification steps are executed in the Android project.
4. **Design system owns values:** color roles, typography, shape/elevation, spacing and motion tokens
   live in the theme/design-system module and are documented in `docs/DESIGN.md`; screens do not
   hardcode visual values.
5. **Hard constraints:** WCAG-relevant contrast targets (body ≥ 4.5:1, large/active ≥ 3:1),
   ≥48dp touch targets, TalkBack semantics, 200% font scale, RTL, window insets, reduced-motion
   behavior and measured GPU cost take priority over any visual effect.
6. **Rendered QA:** Antigravity validates rendered output on an authorized device/emulator where
   available; static reading is never recorded as rendered `PASS`. Without a device or rendered
   artifact, those rows stay `NOT INSPECTED`.

## Consequences

- **Positive:** distinctive Android UI grounded in supported Compose capabilities, without
  unsupported dependencies or fake verification.
- **Negative / trade-offs:** glass effects need explicit fallback paths and device-side performance
  and contrast QA; Rendered QA is blocked until a device/emulator and build exist.
- **Risks / follow-ups:** document actual token/material/motion decisions in `docs/DESIGN.md` when a
  screen adopts them; measure blur/glass cost before shipping heavy effects; any new dependency still
  requires user approval.
- **Verification:** `docs/DESIGN.md` records tokens/materials; QA reports in `qa/QA_REPORT_TASK-<NNN>.md`
  record rendered evidence or `NOT INSPECTED` with the exact missing tool/device.
