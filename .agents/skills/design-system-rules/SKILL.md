---
name: design-system-rules
description: >-
  Use when creating, changing or reviewing Compose UI in this Android app. Enforces Material 3 color
  roles, typography scale, sp/dp units, 4dp spacing grid, shape/elevation tokens, shared components,
  light/dark themes, accessibility semantics, motion rules, adaptive/edge-to-edge behavior and the
  rust-glass / design-taste adaptations without raw values or web-only instructions.
---

# Design System Rules

`docs/DESIGN.md` is the contract; tokens and shared components in the design-system module are the only
source of visual values. Never hardcode colors, type sizes, shapes or arbitrary spacing in screens.

## When to use
- Every new screen, composable, drawable, theme or token change, animation, typography or color change.
- Every UI code review and every rendered QA pass.

## Color
- Use `MaterialTheme.colorScheme` roles (`primary`, `onPrimary`, `primaryContainer`, `surface`,
  `onSurface`, `surfaceVariant`, `outline`, `error`, container roles). No `Color(0x…)` or named colors
  in screens/composables.
- Verify light **and** dark schemes, plus dynamic color if the project enables it.
- Never convey state by color alone; pair with icon, text or shape.
- Contrast: body text ≥ 4.5:1, large text and essential UI components ≥ 3:1; glass/translucent surfaces
  need a contrast check at their worst case.

## Typography and units
- Use the documented Material 3/theme typography styles; text sizes in `sp`, layout dimensions in `dp`.
- Do not set fixed text heights that break with font scale; test up to 200% font scaling.
- Respect the app's type scale and font families; sentence case for labels/buttons unless the brand says
  otherwise. Minimum readable labels ~11–12sp; avoid letter-spacing hacks for fit.

## Spacing, shape, elevation
- Spacing on the 4dp grid (4/8/12/16/24/32/48); use theme/spacing tokens when present, not magic numbers.
- Shapes and elevation from `MaterialTheme.shapes` or documented tokens; no arbitrary corner radii.
- Touch targets ≥ 48dp even when the visual icon is smaller; space adjacent targets enough to avoid
  mis-taps.

## Components and semantics
- Reuse shared components/existing M3 components first (`reuse-before-create`). Extend with defaulted
  parameters/slots rather than forking.
- Icon-only buttons need `contentDescription`; decorative icons paired with text use `null`.
- Interactive elements expose role/state semantics; headings marked where useful; loading/disabled states
  are announced and visually clear.
- UI tests can target `testTag`s when present — do not remove existing tags.

## Layout, edge-to-edge, adaptivity
- Handle window insets via `Modifier.windowInsetsPadding`/`Scaffold`/`safeDrawing`; content must not sit
  under status/navigation bars or the IME when interactive.
- Support compact/medium/expanded widths and rotation where reasonable; use adaptive padding/window size
  classes rather than fixed widths. Support RTL mirroring (`start/end`, no hardcoded left/right).

## Motion
- Use springs/transitions from project tokens; animate only purposeful changes; animations stay
  interruptible and must not block input.
- Honor reduced-motion expectations: avoid large/looping decorative motion for users who request reduced
  motion (use platform/Compose facilities where available).
- One signature motion per flow at most; no gratuitous shimmer/glow everywhere.

## Adaptations (principles only, never frameworks)
- `taste-android-adaptation` (derived from `design-taste-frontend`): art direction, hierarchy,
  typography pairing, spacing rhythm, copy and rendered verification adapted to Compose. Do not apply
  CSS/React/browser instructions to Android.
- `rust-glass-android-adaptation`: borrow translucent material layering, depth, highlight/refraction and
  spring press feedback as Compose styling. Never add the Rust `rust-glass` crate/framework or assume
  desktop APIs in the Android app. Keep blur/GPU cost measured and predictable; provide non-glass
  fallback if performance is poor.
- `universal-ui-ux-engineering` and Material 3 guidance win when they conflict with web-only details.

## Token change procedure
1. Search for an existing token/component (`reuse-before-create`).
2. Change the theme token/component centrally, never in individual screens.
3. Update `docs/DESIGN.md`; verify light/dark and at least one representative screen.
4. QA inspects rendered output where a device/emulator exists; otherwise record `NOT INSPECTED`.

## Review checklist
- [ ] No raw colors/sizes/radii/spacing in UI files.
- [ ] Light and dark verified (or flagged unverified); contrast OK.
- [ ] Touch targets ≥ 48dp; icons labeled; semantics/TalkBack sound.
- [ ] Font scale 200%, RTL, compact/expanded and insets handled.
- [ ] Motion purposeful, interruptible, reduced-motion considered.
- [ ] Components reused/extended; docs updated for token/component changes.
