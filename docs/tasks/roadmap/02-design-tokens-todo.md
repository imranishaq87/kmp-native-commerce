# 02. Design tokens

**Date:** 2026-12-23
**Status:** todo
**Parent:** roadmap

## Objective

Implement the shared token catalog and the native Android and iOS mappings, with no feature screens.

## Scope

`:core:designsystem` tokens from the design-system spec. `:android:designsystem` Compose theme. `iosApp/DesignSystem` SwiftUI theme. Light and dark. Contrast measurement for body text.

## Dependencies

Phase 1 compiles. ADR 0008 is accepted, which it is in the blueprint.

## Acceptance criteria

- Given the token module, when every semantic color role is listed, then light and dark values both exist.
- Given a feature module, when it is searched, then it contains no raw hex color.
- Given the palette, when contrast of `textPrimary` on `background` and `onAccent` on `accent` is measured, then both meet WCAG AA for body text, or the palette is revised before this task is done.
- Given both platforms, when the theme is applied to a token preview surface, then spacing, type roles, and radii match the spec.

## Files and modules

`:core:designsystem`, `:android:designsystem`, `iosApp/DesignSystem`.

## Tests required

A shared test that every color role has light and dark values. Record the contrast measurements in the handover.

## Completion

Not started.
