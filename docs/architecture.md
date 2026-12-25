# Architecture

KMP Native Commerce shares domain rules, use cases, repositories, and MVI state machines in Kotlin. Android renders that state with Jetpack Compose. iOS renders it with SwiftUI.

The Gradle skeleton exists. Feature modules are still created only by the roadmap task that needs them.

## Shape

```text
:core:*                shared infrastructure
:feature:*:{layer}     shared business logic, one bounded context
:bootstrap             composition root
:android:*             Compose UI and Android navigation
androidApp             Android application
iosApp                 SwiftUI application
```

Layer order inside a feature is `:model`, then `:api`, then `:domain` and `:data`, then `:presenter`, then the platform UI module. `:data` and `:presenter` both depend on `:api`. `:presenter` does not depend on `:data`.

Details: [module inventory](reference/module-inventory.md), [module justification](reference/module-justification.md), [feature layers](reference/feature-layers.md), [dependency graph](reference/dependency-graph.md), [bootstrap](reference/bootstrap.md), [platform boundaries](reference/shared-platform.md), [auth boundary](reference/auth-boundary.md).

## Behavior

- [MVI](reference/mvi.md), [concurrency](reference/mvi-concurrency.md), and [iOS store lifecycle](reference/ios-store-lifecycle.md)
- [Navigation](reference/navigation.md)
- [Design system](reference/design-system.md)
- [Data mapping](reference/data-mapping.md)
- [Store API](reference/store-api.md)
- [Mock API](reference/mock-api.md)
- [Security](reference/security.md)

## Decisions

Accepted and proposed records are listed in the [decision index](reference/decision-index.md). Proposed records are part of this review. Task 002 does not add a library whose ADR is still `Proposed`.

## Deferred

| Topic | Status |
|---|---|
| Custom brand font | Platform system fonts until a license is chosen |
| Checkout outbox | Deferred past the first offline slice |
| Application identifiers | Provisional values in `gradle.properties` |
| Task tracking | Docs tracker remains the source of work |

## Related

- [Roadmap](roadmap.md)
- [Coding standards](reference/coding-standards.md)
- [Testing strategy](reference/testing-strategy.md)
- [Delivery gates](reference/delivery.md)
