# CI, performance, and observability

The workflow in [`ci.yml`](../../.github/workflows/ci.yml) runs the shared tests and compiles both apps. The owner switched it off on 2026-12-25, so checks are run locally. See [testing](../testing.md).

The quality gates below are a plan. Ktlint, Detekt, dependency verification, and Swift formatting are **not set up**. [Phase 11](../tasks/roadmap/11-ci-quality-gates-todo.md) holds that work.

## Planned quality gates

| Check | Planned command |
|---|---|
| Kotlin format | `./gradlew ktlintCheck` |
| Detekt, all source sets | `./gradlew check` including the metadata Detekt tasks |
| Shared and Android unit tests | `./gradlew check` |
| Dependency verification | Gradle verification metadata committed in the CI phase |
| Swift format and lint | The SwiftLint and formatter commands phase 11 records after the Xcode project exists |

`maxIssues` for Detekt is 0. A suppressed finding needs a one-line reason at the suppression.

Definition of ready for a feature task: platforms named, layers named, state and intents named, acceptance tests named. Definition of done: those tests executed, docs updated, no secret in the diff.

## Performance

Budgets are set when a screen exists and can be measured. The rules that apply from the first slice:

- The main thread does not parse JSON, query the database, or touch the keystore.
- Lists page at 8 items. They do not load the full catalog.
- Images request the pixel size of the tile ratio in [the design system](design-system.md).
- Reducers stay pure so they stay cheap under the mutex.

No frame-time number is claimed in this document.

## Observability

Logs are structured events with a name and non-secret ids. They omit tokens, emails, passwords, authorization headers, and request bodies. Crash reports use the same redaction before a vendor SDK is added. A vendor SDK requires its own ADR.

Analytics, if added later, use an explicit event enum. Screen views may be recorded. Account identifiers in analytics are out of scope until a privacy review.

## Build identity

Application id and OS floors are the provisional values in [ADR 0014](../decisions/0014-application-identity.md). Release signing is not configured.
