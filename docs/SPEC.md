# SPEC — [App / Feature Name]

> Template. Replace placeholders through the `spec-driven-development` and `interview-me` skills. The architect owns this file. Requirements must be testable; mark unknowns as **OPEN QUESTION** instead of guessing.

## 1. Summary
[One-paragraph description of the product/feature and the problem it solves.]

## 2. Users and jobs
| User / persona | Job to be done | Current pain | Success signal |
|---|---|---|---|
| [persona] | [job] | [pain] | [observable signal] |

## 3. Goals
- [Goal 1 — measurable/verifiable]
- [Goal 2]

## 4. Non-goals
- [Explicitly out of scope for this iteration]

## 5. Assumptions and constraints
- Platform: Android, minSdk/targetSdk per `gradle/libs.versions.toml`; Kotlin + Jetpack Compose + Material 3 unless project says otherwise.
- Offline/network/security/privacy constraints: [list].
- Device/locale/accessibility requirements: [list; default to light/dark, font scale 200%, RTL, TalkBack, 48dp targets].
- Dependencies and permissions allowed: [list; adding any requires user approval].

## 6. Functional requirements

### FR-1 — [Name]
- **Description:** [What the system must do.]
- **Actor:** [user/system]
- **Inputs / preconditions:** [list]
- **Behavior:** [steps, edge cases, errors]
- **Data:** [stored/transmitted, retention]
- **Acceptance criteria (testable):**
  - [ ] Given [context], when [action], then [observable outcome].
  - [ ] Given [error condition], when [action], then [visible recovery].
  - [ ] Empty, loading, error and disabled states specified.

### FR-2 — [Name]
- **Description:**
- **Acceptance criteria:**
  - [ ] [...]

## 7. Non-functional requirements
| Area | Requirement | Verification |
|---|---|---|
| Performance | [e.g., startup/scroll budget] | [Macrobenchmark / JankStats / profiler evidence] |
| Accessibility | WCAG AA contrast, 48dp targets, TalkBack semantics, font scale 200%, reduced motion | QA report + Compose semantics tests |
| Privacy/security | Least-privilege permissions; no telemetry without approval | `android-permissions-security` audit + secret scan |
| Reliability | No crashes/ANRs on key journeys; offline/error behavior | Device QA + ANR audit |
| Design | Follows `docs/DESIGN.md` tokens and taste principles | Rendered QA review |
| Maintainability | Reuse components/tokens; tests for changed behavior | Diff review + tests |

## 8. Out-of-scope / deferred
- [Deferred idea → future backlog; reason]

## 9. Open questions / decisions needed
| ID | Question | Owner | Needed by | Status |
|---|---|---|---|---|
| Q1 | [question] | User/Architect | Before task approval | Open |

## 10. Change log
| Date | Change | Author | Related ADR/task |
|---|---|---|---|
| [YYYY-MM-DD] | Initial template | architect | — |
