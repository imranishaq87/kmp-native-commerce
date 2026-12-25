# Bootstrap composition root

`:bootstrap` is the only production module that constructs repositories, data sources, the HTTP client, the database driver, and the token store. Feature modules declare what they need. They do not build the graph.

Android and iOS call the same root. They do not receive repository implementations.

## What bootstrap may depend on

`:bootstrap` depends on feature `:data` registration, feature `:presenter` factories, `:core:security`, and, after their ADRs are accepted, `:core:network` and `:core:database`. It depends on those modules with `implementation`, so their internal types are not re-exported.

`:bootstrap` does not contain screens, reducers, or DTOs.

## Startup

`start` runs once, before the first store is requested. A second call is ignored. `close` releases the graph when the process is shutting down. Feature code does not call either function.

| Platform | Caller | Config the root needs |
|---|---|---|
| Android | `Application.onCreate` | Application context, for Keystore and later the database driver |
| iOS | `App` initializer | No Android context. Keychain, and later the iOS database driver, are created inside the iOS source set |

The common entry takes a platform config object supplied by the platform source set. Shared feature modules do not see that config.

## API exposed to Android and iOS

After `start`, both platforms may call only this surface:

| API | Returns | Used by |
|---|---|---|
| `start(config)` | Nothing | App entry |
| `session()` | Session state flow and the current guard input | Navigation shell |
| `authStore()` and, as later slices land, one factory per screen store | The presenter store | The platform owner of that store |
| `openLink(link)` | Nothing. Parses the link and keeps the route as pending | App entry |
| `pendingRoutes()`, `consumePending()` | The pending route flow, and the route it clears | Navigation shell |
| `close()` | Nothing | Process shutdown |

A store factory returns the presenter public API: state, `dispatch`, effects, and `close` on the store. It does not return a use case or a repository.

Android feature modules and iOS feature packages depend on the store types from `:feature:<name>:presenter`. They obtain the instance from the factory. They do not construct the store, because construction needs use cases that need repositories.

## What is not exposed

- DTOs, repository implementations, Ktor clients, SQLDelight drivers
- `SecureTokenStore` implementations
- Koin, if [ADR 0011](../decisions/0011-koin.md) is accepted. The factories above stay the platform API either way
- Feature `:data` registration functions, which only `:bootstrap` calls

iOS links the framework built from `:bootstrap`. Swift sees public Kotlin declarations on that graph. `internal` data types stay out. Swift feature code uses the factory and the presenter contract.

## Session

`session()` is the shell's input to the route guard. Login and signup stores update the session through their use cases. The shell observes `session()` and performs the redirect. A feature screen does not navigate by reading session state itself. See [navigation](navigation.md).
