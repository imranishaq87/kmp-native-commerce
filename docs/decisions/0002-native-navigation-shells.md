# 0002. Keep navigation widgets on the platform

**Status:** Accepted

## Context

Each platform already has a navigation stack and a tab bar that users expect, including system back gestures and state restoration. A shared navigation library would own those widgets from Kotlin.

## Decision

Android uses Jetpack Navigation for Compose. iOS uses `NavigationStack` and `TabView`. `:core:navigation` publishes route values, a deep-link parser, and a session guard. It does not host a stack.

## Consequences

Back stacks, transitions, and restoration are platform code. Route policy is tested once in shared tests. A shared navigation framework such as Decompose is not added. Deep links must be parsed by the shared parser so the two apps cannot drift on path shape.
