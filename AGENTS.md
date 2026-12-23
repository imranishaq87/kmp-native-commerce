# AGENTS.md

Operating contract for AI coding agents in this repository. Human-facing docs live under `docs/`.

## Read before editing

1. `docs/tasks.md` for the active task and any blocker.
2. The task file linked from that index.
3. `docs/architecture.md`, the decision index it links to, and `docs/reference/feature-layers.md` plus `docs/reference/bootstrap.md` before changing a module boundary.
4. The reference page for the area you will change.

Do not start a later task while an earlier task is `blocked` or `doing`. Task 002 stays unstarted until the owner approves Task 001.

## Product constraints

- Shared code is Kotlin Multiplatform business logic.
- Android UI is Kotlin and Jetpack Compose, in Android library modules.
- iOS UI is Swift and SwiftUI, in `iosApp`.
- Screen navigation is Android Navigation and iOS `NavigationStack` / `TabView`. Shared code publishes route values from `:core:navigation`.
- Feature modules depend on core modules and on their own lower layers. They do not depend on other features.
- A screen renders state and sends intents. Use cases and the store perform business work.
- API DTOs stay inside the feature `:data` module. Presentation state carries presentation models.
- The mock API is a fixture. Describe it as a fixture in docs, logs, and UI copy.

## Engineering constraints

- Add a Gradle module only when the current task's module list includes it.
- Publish a small public API. Mark implementation types `internal`.
- Declare every project dependency in that module's `build.gradle.kts`.
- Use structured concurrency. Production code uses a store scope, `viewModelScope` on Android, or a scope the caller owns and cancels.
- Keep secrets, tokens, passwords, and raw payment data out of source, logs, and docs.
- Record thresholds, test results, and build output only after you have run them.

## Quality

When Kotlin or Swift code exists, follow `docs/reference/coding-standards.md`. Do not add a formatter config that contradicts that page.

## Git

- Commit, tag, or push only when the owner asks in the current request.
- Leave history intact. Do not force-push.
- Do not commit `.env`, keystores, or `local.properties`.

## End of every session

Update `docs/tasks/foundation/02-handover-doing.md` from the commands you actually ran:

- What was completed
- What changed
- `git status` and the current branch
- Tests and builds executed, including commands that were not run
- Known issues
- Remaining tasks
- The next file to open and the first action there

If a durable rule changed, update the reference doc or add an ADR in the same session.

## Smallest change

Prefer the Kotlin and Swift standard libraries and an existing module. Add a dependency only after its ADR is `Accepted`.
