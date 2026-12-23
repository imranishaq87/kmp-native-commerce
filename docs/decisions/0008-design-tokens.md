# 0008. Share design tokens and implement components natively

**Status:** Accepted

## Context

Android Compose and iOS SwiftUI must look like one product. Sharing widgets through Compose Multiplatform is ruled out by ADR 0001. Hardcoded colors inside feature screens would drift.

## Decision

`:core:designsystem` owns semantic tokens. Android and iOS each map those tokens into native theme values and native components. Feature screens use the roles and components, not raw visual values.

## Consequences

A brand change is one token edit plus two mappings. Components are written twice. The initial palette and scale are in [design system](../reference/design-system.md).
