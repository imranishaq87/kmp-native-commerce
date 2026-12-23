# Module justification

A Gradle module is added when a compile-time boundary is required. The count of modules is a result of those boundaries. Phase 1 creates only the modules that phase lists. Feature modules are created by the phase that builds that context.

## When a module is justified

Create the module if at least one of these is true:

- Another module must compile against a public API without seeing the implementation.
- The allowed dependency direction would be unenforceable if the code lived in the caller's module.
- The code is shared infrastructure used by more than one feature.
- The code is a platform UI boundary that must not see `:data`.

Do not create a module only because a screen has a name, or only to match the size of the target inventory.

## Core modules

| Module | Why it is separate |
|---|---|
| `:core:model` | Shared types must be usable by every feature without a feature depending on another feature. |
| `:core:mvi` | The store contract is shared by every presenter and must not pull in a feature. |
| `:core:navigation` | Route parsing and the session guard are shared by both shells and must stay free of UI widgets. |
| `:core:network` | One HTTP configuration serves every feature `:data` module. Created only after [ADR 0015](../decisions/0015-ktor-client.md). |
| `:core:database` | One driver and schema serve the features that cache. Created only after [ADR 0010](../decisions/0010-sqldelight.md). |
| `:core:security` | Token storage is shared and must not be reimplemented inside auth `:data` where other features could not depend on it without depending on auth. |
| `:core:designsystem` | Tokens are shared by both native UIs and must not live in an Android-only module. |
| `:core:testing` | Fakes are shared by tests and must stay off the production classpath. |
| `:bootstrap` | One composition root keeps `:data` out of UI modules on both platforms. |

## Feature layers

Each context that is built gets the layers in [feature layers](feature-layers.md), because each boundary has a different consumer:

| Layer | Consumer that must not see the next implementation |
|---|---|
| `:model` | `:api`, `:domain`, `:data`, and `:presenter` |
| `:api` | `:domain` and `:data` |
| `:domain` | `:presenter` |
| `:data` | `:bootstrap` only |
| `:presenter` | Android and iOS UI |

If a future context truly has no types of its own, it uses `:core:model` and does not get an empty `:model` module. The contexts already named each have their own types, so each is expected to need `:model` when that context is built.

## Feature contexts

| Context | Why it is its own group |
|---|---|
| auth | Session creation and teardown. See [auth boundary](auth-boundary.md). |
| catalog | Product read model, paging, and details. |
| cart | Mutable lines and totals. Catalog must not compile against cart writes. |
| wishlist | Saved ids, independent of cart lines. |
| checkout | The purchase transaction, which must not pull order history into its compile graph. |
| orders | History of placed orders, read after checkout has finished. |
| profile | Account profile fields. Tokens stay in `:core:security`. |

## Android and iOS

| Module | Why it is separate |
|---|---|
| `:android:designsystem` | Compose components are reused by every Android feature and must not live in `:androidApp`. |
| `:android:navigation` | The tab shell depends on route values and hosts feature graphs. Feature UI modules must not depend on the shell. |
| `:android:feature:<name>` | That feature's Compose screens compile against its presenter and the design system, and not against another feature's UI. |
| `:androidApp` | Manifest, application class, and the call to `bootstrap.start()`. |

iOS uses the same boundaries as Swift packages or Xcode groups. They are not Gradle modules, because SwiftUI is not compiled by Gradle.

## Not separate modules

| Concept | Where it lives | Why |
|---|---|---|
| Login screen | Auth UI | Same session aggregate as signup |
| Signup screen | Auth UI | Same session aggregate as login |
| Home | Catalog UI | Home is the catalog root |
| Product details | Catalog UI | Same product read model |
| Tab bar | Platform navigation | Widgets stay on the platform |
