# Coroutines

Project rules for every module. `DispatcherProvider` below is a planned interface and does not exist yet; `MviStore` takes a dispatcher instead. The store-specific cases are in [MVI concurrency](mvi-concurrency.md).

## Structured concurrency

Every coroutine has a parent job. The store scope, an Android `viewModelScope`, and a test scope are the parents this project uses. `GlobalScope` is not used. A scope created for a screen is cancelled in the matching teardown.

`SupervisorJob` is reserved for the store scope so one command failure does not cancel unrelated commands. Child work inside a single command uses the default child job so a failure cancels that command's siblings.

## Dispatchers

Inject `DispatcherProvider`. `Main` is for UI collection. `Default` is for CPU and parsing. `IO` is for network, database, and keystore calls. A blocking Java or Darwin call runs inside `withContext(provider.io)`.

`runBlocking` is limited to the rare bridge that a platform API forces to be synchronous, and it is not called on the main thread. Tests use `runTest`.

## Flow

| Need | Type |
|---|---|
| Current screen state | `StateFlow`, updated only by the store |
| One-shot navigation or message | `Channel` exposed as `Flow` |
| A cold stream a repository emits | `Flow` |

`StateFlow` conflates. It is correct for state and wrong for a sequence of events. `SharingStarted.WhileSubscribed(5_000)` is the sharing policy when a cold flow is converted for UI. `Eagerly` and `Lazily` keep upstream work after the user has left.

Search uses `flatMapLatest` or an explicit cancelled `Job`. Parallel independent reads may use `async` inside one parent. `flatMapMerge` is not the default.

## Errors

Command coroutines catch the failures they can classify, then dispatch a result intent. They rethrow `CancellationException`. A collector uses `catch` on the flow rather than a `try/catch` wrapped around `collect` that also swallows cancellation.

Unhandled exceptions on the store scope go to a handler that dispatches a failure intent when a screen is attached, and logs a non-sensitive event when the scope is closing.

## Collection

Android production screens use lifecycle-aware collection. Previews may use the plain collector. iOS starts collection on appear and cancels on disappear. Both collect effects in one long-lived collector keyed by the store, not by a state field.

## Mutex

The store mutex serializes reducer application. A `Mutex` is also the right lock around any other suspend read-modify-write. A blocking `synchronized` lock is not used from a coroutine.
