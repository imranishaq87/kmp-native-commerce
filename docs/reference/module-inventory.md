# Module inventory

This is the target inventory. A module is created by the roadmap task that first needs it. Empty modules are not added in advance.

A Gradle module exists when another module must compile against its public API, when a dependency direction must be unenforceable inside a larger module, or when the code is shared infrastructure. Screens that share one aggregate stay in one bounded context. The reason for each module is in [module justification](module-justification.md). Layer ownership is in [feature layers](feature-layers.md).

## Screen map

| Product concept | Home | Reason |
|---|---|---|
| Login, signup, logout | `:feature:auth` | One session aggregate. See [auth boundary](auth-boundary.md) |
| Home, catalog, product details | `:feature:catalog` | One read model of products |
| Cart | `:feature:cart` | Line items and totals |
| Wishlist | `:feature:wishlist` | Saved product ids |
| Checkout | `:feature:checkout` | Purchase transaction |
| Orders | `:feature:orders` | Placed-order history |
| Profile | `:feature:profile` | Account profile, not tokens |
| Tab bar, back stacks | `:android:navigation`, `iosApp/Navigation` | Platform shells |
| Route values, guards | `:core:navigation` | Shared policy, no widgets |

Home is the catalog tab root. Product details is a catalog route. A later `:feature:product` split happens only when product writes (reviews, questions) would force the list module to recompile.

## Shared core

| Module | Public responsibility |
|---|---|
| `:core:model` | `Money`, typed ids, `Page`, `AppError`, `Freshness` |
| `:core:mvi` | `Store`, `Reducer`, `ReduceResult`, effect channel |
| `:core:navigation` | Route values, deep-link parser, guard policy |
| `:core:network` | HTTP factory, envelopes, failure classification. After [ADR 0015](../decisions/0015-ktor-client.md) |
| `:core:database` | SQLDelight driver and schema. After [ADR 0010](../decisions/0010-sqldelight.md) |
| `:core:security` | `SecureTokenStore` and session-expiry policy |
| `:core:designsystem` | Semantic tokens. No widgets |
| `:core:testing` | Fakes and fixtures. Test classpath only |
| `:bootstrap` | Composition root. Public API is in [bootstrap](bootstrap.md) |

## Feature layers

For `auth`, `catalog`, `cart`, `wishlist`, `checkout`, `orders`, and `profile`:

| Module | Public API | Internal |
|---|---|---|
| `:feature:<name>:model` | Feature types | Nothing else |
| `:feature:<name>:api` | Repository interfaces | — |
| `:feature:<name>:domain` | Use case classes | Rule helpers |
| `:feature:<name>:data` | DI registration only | DTOs, mappers, API, repository |
| `:feature:<name>:presenter` | `Store`, state, intents, effects | Reducer and executor |

`:core:testing` is never an `implementation` dependency of a production module.

## Android

| Module | Responsibility |
|---|---|
| `:android:designsystem` | Compose theme and components mapped from tokens |
| `:android:navigation` | `NavHost`, tab bar, per-tab back stacks |
| `:android:feature:<name>` | Compose screens for that context |
| `:androidApp` | `Application`, manifest, startup call into `:bootstrap` |

## iOS

`iosApp` is an Xcode project. Swift package boundaries match the Android UI modules: `DesignSystem`, `Navigation`, and one package per feature UI. They are not Gradle modules. The shared framework is the `:bootstrap` binary.

## Public surface

`:model` types are public. `:api` exposes interfaces. `:domain` exposes use cases. `:data` exposes only its registration function. `:presenter` exposes the store and the contract types. Android feature modules expose their navigation-graph registration and screen entry. iOS feature packages expose their root view.

Cross-feature work goes through the app shell. Catalog emits an effect carrying a product snapshot. The shell dispatches a cart intent with that snapshot. Cart defines `CartProductSnapshot` in `:feature:cart:model` and does not import catalog.

Cart and checkout read stock through `StockSource` in `:core:model`. `:feature:catalog:data` implements it, and `:bootstrap` connects them, so neither feature depends on catalog.
