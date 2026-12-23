# 01. Gradle skeleton

**Date:** 2026-12-23
**Status:** done
**Parent:** roadmap

## Objective

Create a compiling multi-module Gradle project with empty Android and iOS shells and no feature screens.

## Scope

Version catalog, convention plugins, core modules required by the accepted library decisions, `:bootstrap`, `:androidApp`, and `iosApp`.

## Dependencies

Task 001 approved. Library ADRs accepted by the owner on 2026-12-23.

## Acceptance criteria

- Android debug APK assembles.
- iOS simulator and device debug frameworks link.
- Versions live in `gradle/libs.versions.toml`.
- `settings.gradle.kts` includes only the skeleton modules.
- Shells show a neutral empty root.

## Files and modules

See the Task 002 handover.

## Tests required

Compile checks only. No feature tests.

## Completion

Implementation and compile checks finished on 2026-12-23. Waiting for owner approval before Task 003. Nothing was committed.
