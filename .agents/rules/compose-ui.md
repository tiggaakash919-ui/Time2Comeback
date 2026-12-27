---
trigger: glob
description: "Jetpack Compose / Material 3 UI rules for this project: shared components and theme tokens only, accessibility, adaptive layouts, edge-to-edge, motion and honest rendered QA."
globs: "*.kt, *.xml, *.webp, *.png, *.svg"
---

# Compose UI & Design System Rules

- Read `docs/DESIGN.md` and `.agents/skills/design-system-rules/SKILL.md` before editing UI.
- Use `MaterialTheme.colorScheme`, `MaterialTheme.typography`, `MaterialTheme.shapes` and project
  tokens; never hardcode colors, font sizes, radii or arbitrary spacing in screens.
- Reuse shared components; extend with defaulted parameters/slots instead of copying. New generic
  components belong in the design-system/theme location, not a feature screen file.
- Support light and dark themes, font scale up to 200%, RTL (`start/end`), compact/expanded widths and
  edge-to-edge window insets (`Scaffold`/`WindowInsets`).
- Accessibility: 48dp touch targets, content descriptions for meaningful icons/images, semantics for
  custom controls, state never conveyed by color alone, logical focus order.
- Motion: purposeful and interruptible; honor reduced-motion guidance; avoid offscreen/looping work.
- Render verification belongs to Antigravity `qa` (`qa/QA_REPORT_TASK-<NNN>.md`). Without a device or
  rendered artifact, mark UI checks `NOT INSPECTED`; never claim visual verification from code reading.
- Visual adaptations (rust-glass / taste Android): principles only in Compose; no Rust framework, no
  web/CSS/React/browser instructions copied into Android.
