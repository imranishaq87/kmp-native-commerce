# 05. Navigation shells

**Date:** 2026-12-23
**Status:** todo
**Parent:** roadmap

## Objective

Add tab shells, per-tab back stacks, the shared route parser, and the session guard, with empty tab roots.

## Scope

`:core:navigation`, `:android:navigation`, `iosApp/Navigation`. Tab roots are empty placeholders for the four tabs. Login is not built yet; the guard is tested as a pure function.

## Dependencies

Phase 1. ADR 0002. ADR 0014 for the deep-link host before any App Link is registered.

## Acceptance criteria

- Given a product path, when the parser runs, then it returns the product route with a typed id.
- Given an unknown path, when the parser runs, then it returns `Unrecognized`.
- Given an anonymous session and a protected route, when the guard runs, then it returns `RedirectToLogin` and keeps the pending route.
- Given the Android and iOS shells, when the user switches tabs and returns, then each tab keeps its own stack.
- Given logout is simulated at the shell, when back is pressed, then a signed-in stack is not reachable.

## Files and modules

`:core:navigation`, `:android:navigation`, `iosApp/Navigation`, app entry points.

## Tests required

JVM parser and guard tests. Android and iOS navigation tests for tab isolation and back. Record commands and results.

## Completion

Not started.
