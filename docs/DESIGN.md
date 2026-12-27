# DESIGN — [App Name] Design System

> Template owned by OpenCode `architect` with input from Antigravity QA. Code is the source of truth once implemented; record the implemented values here and flag drift. Apply `design-taste-frontend` (official web skill, keep unmodified), `taste-android-adaptation`, `rust-glass-android-adaptation` and `universal-ui-ux-engineering` for Android decisions only; do not import web/CSS/React instructions into Android code.

## 1. Art direction
- Audience / job: [who, what they need to accomplish]
- One thing to remember: [single memorable idea]
- Three adjectives: [e.g., calm, precise, tactile]
- Reference / relationship borrowed (not copied): [reference + what relationship you borrow]
- Display face + text face: [font families; licenses verified]
- Density: [comfortable/compact]; brand elements: [logo/wordmark/mascot usage]
- Anti-slop bans for this app: [e.g., no default M3 purple, no decorative glow, no fake metrics, no card trios]

## 2. Color roles (Material 3)
Do not hardcode hex values in screens. Use the project's `MaterialTheme.colorScheme` roles and record both light and dark values here when implemented.

| Role | Light | Dark | Usage |
|---|---|---|---|
| primary / onPrimary / primaryContainer | [token] | [token] | Primary CTA, active selection |
| secondary / tertiary | [token] | [token] | Optional supporting accent; at most one focus accent |
| surface / onSurface | [token] | [token] | Default surfaces/text |
| surfaceVariant / onSurfaceVariant | [token] | [token] | Secondary text/containers |
| outline / outlineVariant | [token] | [token] | Borders/dividers |
| error / onError | [token] | [token] | Errors with icon/text, never color alone |
| surfaceContainer* roles | [token] | [token] | Tiered surfaces, sheets, cards |

Rules: body text ≥4.5:1, large/active ≥3:1, verify worst-case endpoint over gradients/glass; do not use pure black/white as large grounds; no color-only status; dynamic color policy: [enabled/disabled, why].

## 3. Typography
| Style | Font family | Size (sp) | Line height (sp) | Weight | Usage |
|---|---|---|---|---|---|
| displayLarge / displayMedium | [family] | [size] | [lh] | [wt] | Hero/scores only |
| headlineMedium / titleLarge | [family] | [size] | [lh] | [wt] | Section/page titles |
| titleMedium / bodyLarge | [family] | [size] | [lh] | [wt] | Body/primary rows |
| bodyMedium / labelLarge | [family] | [size] | [lh] | [wt] | Secondary/labels/buttons |
| numbers | [family] | — | — | — | Tabular figures for any updating/comparing number |

Rules: `sp` for text, `dp` for spacing/layout; system font scale must work up to 200% without clipping; sentence case; 11–12 sp minimum labels; define fallback fonts.

## 4. Spacing, shape, elevation
- Spacing scale (4dp grid): `4 / 8 / 12 / 16 / 20 / 24 / 32`; screen horizontal inset: `[16/20]`; gaps: `[8–16]`.
- Shape scale (document exact tokens): [e.g., small 8dp, medium 12dp, large 16dp, hero 28dp, pill 999dp; or project's Material 3 shapes].
- Elevation: [prefer 0dp + tonal surface/hairline border; document exceptions and shadows].
- Touch targets: ≥48dp/min 48x48dp interactive area; ≥8dp spacing between adjacent targets.
- Window insets: edge-to-edge via `enableEdgeToEdge` + `WindowInsets`; status/nav/IME handling for Scaffold/lazy content; never double-apply insets.

## 5. Liquid-glass guidance (rust-glass adaptation)
- Is this app using glass? [yes/no; where]. Remember: rust-glass is a Rust desktop framework; only adapted visual/interaction principles apply on Android.
- Surface materials: [which roles use regular/clear/thick glass; most surfaces stay calm/neutral; no glass-on-glass, no glass without content behind].
- Blur/refraction tier: [Compose-only translucent fallback (all APIs) / RenderEffect blur API 31+ / AGSL API 33+ only if measured]; fallback path documented.
- Contrast: scrim/tint behind text and controls over glass; verify measured contrast; preserve TalkBack semantics and press feedback.
- Motion: spring-driven, interruptible, localized press glow; reduced motion removes ambient/overshoot while preserving ripples/state.
- Performance budgets and quality tiers: [record measurement plan/device].

## 6. Components inventory
| Component | Path / composable | States covered | Used on | Notes |
|---|---|---|---|---|
| [Button/GlassCard/etc.] | [path] | default/pressed/focused/disabled/loading | [screens] | reuses tokens |

New components require `reuse-before-create` evidence in the task. Preserve existing test tags, route names and public APIs unless the task explicitly changes them.

## 7. Motion
| Motion | Trigger | Spec (duration/spring) | Reduce-motion behavior | Verification |
|---|---|---|---|---|
| [press feedback] | press | [ripple/spring] | Ripple/feedback preserved | [QA + Compose test] |
| [screen transition] | navigate | [spec] | [short crossfade/instant] | [QA] |

Rules: micro-interactions 150–300ms, complex ≤400ms; animate transform/alpha/draw phase; no infinite state reads in composition; one signature motion per flow at most.

## 8. Imagery, icons and copy
- Icon family: [Material Symbols/other]; no emoji-as-icons; content descriptions.
- Imagery policy: [when/how images/illustrations are used; no placeholder stock that misrepresents content].
- Copy voice: plain, specific, verb+object button labels, errors state cause + recovery, no fake claims/metrics.

## 9. Screen states matrix
Every async screen must define: loading (shaped placeholder), empty (actionable), error (retry/recovery), disabled (with reason), success; plus light/dark, compact/expanded, font scale 200%, RTL, TalkBack.

## 10. Verification
Rendered verification follows `ui-qa-gate`, `taste-android-adaptation` verification rules and `design-taste-frontend` intent. Record screenshots/evidence in `qa/QA_REPORT_*.md` with PASS / FAIL / NOT INSPECTED. Static-only checks cannot mark rendered rows PASS.
