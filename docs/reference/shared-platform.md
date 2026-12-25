# Shared and platform boundaries

## Shared Kotlin

| Responsibility | Module |
|---|---|
| Identifiers, money, pages, errors, the stock contract | `:core:model` |
| Reducer, store, effects | `:core:mvi` |
| Route values and guard decisions | `:core:navigation` |
| Repository interfaces and use cases | feature `:api` and `:domain` |
| DTO mapping, cache policy, mock or remote data | feature `:data` |
| Screen state, intents, validation flags | feature `:presenter` |
| Token storage contract | `:core:security` |
| Token colors, spacing, type roles, radii | `:core:designsystem` |

Shared code has no Jetpack Compose, SwiftUI, Android `View`, or UIKit imports.

## Android

| Responsibility | Module |
|---|---|
| `Color`, `TextStyle`, `Shape`, components | `:android:designsystem` |
| Jetpack Navigation for Compose, tab bar, back stacks | `:android:navigation` |
| Screens that collect state and send intents | `:android:feature:*` |
| Process start, manifest, deep-link intent filters | `:androidApp` |
| `ViewModel` that owns a store and cancels it in `onCleared` | the Android feature module |
| Keystore-backed token encryption | `:core:security` `androidMain` |

The Android `ViewModel` is a lifecycle adapter. The state machine stays in the shared store.

## iOS

| Responsibility | Where |
|---|---|
| `Color`, `Font`, `Shape`, components | `iosApp/DesignSystem` |
| `TabView`, `NavigationStack`, per-tab paths | `iosApp/Navigation` |
| Screens | `iosApp/Features/<Name>` |
| App entry and URL handling | `iosApp` |
| Keychain token storage | `:core:security` `iosMain` |
| Collecting `StateFlow` for SwiftUI | the bridge in [ADR 0013](../decisions/0013-swift-state-bridge.md) |

SwiftUI starts collection on appear and cancels collection on disappear. Cancelling collection does not close the store. Ownership, cancellation, and disposal are in [iOS store lifecycle](ios-store-lifecycle.md).

## Composition root

`:bootstrap` builds the object graph. Android and iOS call the surface in [bootstrap](bootstrap.md). Feature modules do not start the graph, a database, or a token store themselves.

## What stays duplicated on purpose

Visual components, navigation widgets, date and currency formatters, and accessibility traits are implemented twice. The inputs are shared: tokens, route values, `Money`, `Instant`, and presentation state. Formatters use the platform locale so Android and iOS follow their system language and RTL settings.

## Framework export

iOS links one Kotlin/Native framework produced from `:bootstrap`. Public Kotlin declarations in the exported graph are visible to Swift. `internal` DTOs and repository classes stay out of that surface. Swift feature code uses presenter contracts.
