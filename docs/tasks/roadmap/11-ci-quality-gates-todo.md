# 11. CI and quality gates

**Date:** 2026-12-23
**Status:** todo
**Parent:** roadmap

## Objective

Add automated checks for formatting, Detekt, unit tests, dependency verification, and Swift lint, and record the commands that actually ran.

## Scope

GitHub Actions workflow, Detekt and Ktlint configuration, Gradle dependency verification metadata, SwiftFormat or `swift-format`, and SwiftLint. `allWarningsAsErrors` only if the build is already warning-clean.

## Dependencies

Phase 1 at minimum. Swift checks require `iosApp`. Full feature tests require the slices that own them; this task wires whatever tests exist and does not invent missing ones.

## Acceptance criteria

- Given a pull request, when CI runs, then format, Detekt, and unit tests are required checks.
- Given a Detekt finding, when `maxIssues` is 0, then the check fails.
- Given dependency verification metadata, when a dependency checksum changes unexpectedly, then the build fails.
- Given the workflow log, when this task is closed, then the handover quotes the run URL or states that the workflow has not been pushed.
- Given Swift sources, when lint runs, then the limits in the coding standards are the configured limits.

## Files and modules

`.github/workflows/`, `detekt.yml`, `.editorconfig`, Swift lint config, `gradle/verification-metadata.xml`.

## Tests required

The CI run itself. Record the run result. Do not mark the task done from a local assumption.

## Completion

Not started.
