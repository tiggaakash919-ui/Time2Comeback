---
name: reuse-before-create
description: >-
  Use before adding any Compose component, ViewModel, repository, navigation route, design token,
  utility, resource or dependency in this Android project. Forces a real search of existing code and an
  explicit reuse / extend / create decision so screens stay visually and structurally consistent.
---

# Reuse Before Create

## Purpose
Prevent duplicate UI components, parallel state holders, one-off design tokens and redundant
dependencies. New code is the last option, not the default.

## When to use
- Before creating any composable, screen, modifier, helper, ViewModel, repository, data source, DTO,
  entity, route, drawable, icon or string resource.
- Before adding a dependency to `gradle/libs.versions.toml` or a module `build.gradle.kts`.
- While implementing any task and while reviewing a diff.

## Workflow
1. Read `docs/CODEBASE_MAP.md` (Reusable components / Tokens / Data sections) and `docs/DESIGN.md`.
2. Search the actual code — do not trust memory or the map alone:
   ```sh
   rg -n "@Composable" --glob '*.kt'
   rg -n "MaterialTheme\.(colorScheme|typography|shapes)" --glob '*.kt'
   rg -n "class .*ViewModel|interface .*Repository|@Entity|@Dao" --glob '*.kt'
   rg -n "<string|<color|<dimen|<style" --glob '*.xml' .
   find . -path '*src/main/res/drawable*' -type f
   ```
   Check `libs.versions.toml` and the relevant module `build.gradle.kts` for libraries already present.
3. List candidates with exact `path:Symbol` and evaluate fit (behavior, styling, semantics, API).
4. Choose and record the decision:
   - **Reuse** — existing symbol satisfies the need unchanged.
   - **Extend** — add a defaulted parameter, slot, state or variant; existing call sites must keep
     compiling and look unchanged by default.
   - **Promote** — move a duplicated local component into the shared design-system module and reuse it.
   - **Create** — only when reuse/extension would distort the existing component's purpose or public API.
     Name the closest existing option and the reason it does not fit.
5. Never create a new color/type/shape/spacing token when a theme token exists. Never add a dependency
   if the Android SDK, Kotlin stdlib, Compose, Material 3, coroutines or an already-pinned library covers
   the need.
6. Add findings to the task handoff under "Reuse check".

## Output contract
```text
Reuse check (TASK-NNN):
- Existing: ui/components/AppCard.kt:AppCard — reused / extended with <param> (defaults preserve current look)
- Existing: ui/theme/Color.kt:LocalGlassTokens — reused tokens only
- New: feature/foo/FooState.kt — created because no existing state holder covers <reason>
- Dependency: none added (used existing kotlinx-coroutines from libs.versions.toml)
```
If creating new, explain why extension was rejected.

## Guardrails
- Do not copy code out of another screen or module; promote or extract it.
- Do not fork Material 3 components for a one-off color or radius; adjust a token or pass a theme token.
- Do not add a library for a single utility the platform provides.
- Ask the user before adding any dependency.

## Done when
- Every new component/token/dependency has a documented "Create because…" reason.
- No duplicated composable, state holder, token, resource or dependency was introduced.
