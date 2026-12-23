# Feature layers

Each bounded context is five Gradle modules. A layer owns one kind of work. Another module compiles against the public API listed here and against nothing else.

Creation stays incremental. A layer module is added when the phase that builds that context needs the boundary. An empty layer is not added to complete a set. See [module justification](module-justification.md).

## `:feature:<name>:model`

Owns the feature's domain types: value classes, aggregates, and sealed results that more than one layer of this feature must name. Shared types such as `Money` and `AppError` stay in `:core:model`.

| | |
|---|---|
| Allowed dependencies | `:core:model` when a feature type contains a shared type |
| Public API | The feature types |
| Hidden | Nothing that other layers of this feature need to name |

`:model` contains no repository interface, no use case, and no mapper.

## `:feature:<name>:api`

Owns repository interfaces and, when the feature publishes a contract another core module must call, that interface only. Implementations live in `:data`.

| | |
|---|---|
| Allowed dependencies | This feature's `:model`, and `:core:model` if a signature uses a shared type |
| Public API | Repository interfaces |
| Hidden | Implementations, DTOs, caches |

`:api` does not depend on `:domain`, `:data`, or `:presenter`.

## `:feature:<name>:domain`

Owns use cases and business rules. Each use case is one class with `operator fun invoke`. Rules that two presenters in this feature share live here, including credential checks used by both login and signup.

| | |
|---|---|
| Allowed dependencies | This feature's `:api` and `:model`, `:core:model` |
| Public API | Use case classes |
| Hidden | Private rule helpers |

`:domain` calls repository interfaces. It does not depend on `:data`, Ktor, SQLDelight, or the token store implementation. A presenter depends on use cases, including a use case that only forwards one repository call, so the presenter-to-domain boundary stays mechanical.

## `:feature:<name>:data`

Owns DTOs, serializers, mappers, the mock or remote API, local data sources, and the repository implementation.

| | |
|---|---|
| Allowed dependencies | This feature's `:api` and `:model`; `:core:network`, `:core:database`, and `:core:security` when that feature needs them |
| Public API | The registration function that `:bootstrap` calls |
| Hidden | DTOs, mappers, API interfaces, repository classes, all `internal` |

`:data` does not depend on `:domain` or `:presenter`. It maps to domain types before returning from a repository. Android and iOS modules do not depend on `:data`.

## `:feature:<name>:presenter`

Owns the screen store, immutable state, intents, commands, effects, the reducer, and the mapping from domain results to presentation state.

| | |
|---|---|
| Allowed dependencies | This feature's `:domain` and `:model`, `:core:mvi`, `:core:navigation`, `:core:model` |
| Public API | Store type, state, intents, effects, and any `Saved` restoration type |
| Hidden | Reducer, command types, executor |

`:presenter` does not depend on `:api`, `:data`, Compose, or SwiftUI. The UI sends intents and renders state. It does not call a use case.

## Who may depend on whom

```text
:model  ←  :api  ←  :domain  ←  :presenter  ←  platform UI
              ↑
            :data  ←  :bootstrap
```

`:data` and `:domain` both depend on `:api`. They do not depend on each other. Platform UI depends on `:presenter` of the same feature only.

Cross-feature calls do not add a layer dependency. The shell reads an effect from one presenter and dispatches an intent to another. See [auth boundary](auth-boundary.md) for the login and signup case, and [bootstrap](bootstrap.md) for construction.
