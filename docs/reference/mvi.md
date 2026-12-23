# MVI

Shared MVI is a store plus a pure reducer. Android and iOS both call `dispatch` and read one `StateFlow`. Neither platform runs business work from the view.

The contract below is the behavior `:core:mvi` must implement in [phase 3](../tasks/roadmap/03-mvi-core-todo.md). After that module exists, its KDoc is the API reference and this page remains the behavioral spec.

## Loop

1. The UI sends an intent.
2. The store applies `reduce` under a mutex and writes the returned state.
3. The store starts any returned commands on its scope.
4. The store sends any returned effects into a `Channel`.
5. A command finishes by dispatching a result intent, which re-enters at step 2.
6. The UI renders the latest state. It handles each effect once.

`MutableStateFlow.update` can run its lambda more than once. The reducer and its commands therefore run under a `Mutex`, and the state write is a single assignment inside that lock. Commands and effects run after the lock is released.

## Types

```kotlin
data class ReduceResult<S, C, E>(
    val state: S,
    val commands: List<C> = emptyList(),
    val effects: List<E> = emptyList(),
)

fun interface Reducer<S, I, C, E> {
    fun reduce(state: S, intent: I): ReduceResult<S, C, E>
}
```

- `S` is one immutable data object per screen. It has defaults so the initial value needs no arguments.
- `I` is a sealed interface. Names are user or system events: `LoginSubmitted`, `LoginSucceeded`, `LoginFailed`.
- `C` is work the store must start: `SubmitLogin`. The reducer returns commands. It does not call repositories.
- `E` is a one-shot UI event: navigation, or a transient message. A banner that stays visible is state.

## Reducer duties

The reducer is synchronous and free of I/O, clocks, and random values. It:

- applies field edits and derived flags such as `canSubmit`
- moves a region among `Idle`, `Loading`, `Refreshing`, `Empty`, `Content`, and `Failed`
- ignores a submit intent while that submission is `Loading`
- returns the command for a submit only on the transition into `Loading`
- records field-error codes from a failure intent
- returns navigation effects from success intents

`canSubmit` is calculated in the reducer from field codes and the submission phase. The UI reads the flag and does not reimplement the rule.

## UI duties

Android `FooScreen` collects state with lifecycle awareness and effects in one `LaunchedEffect` keyed by the store. `FooContent` receives `state` and `(Intent) -> Unit`.

SwiftUI keeps the same split: a container starts collection, a content view takes state and a dispatch closure.

Views do not call use cases, repositories, or the token store.

## What is not an effect

`SharedFlow` is not the effect channel. A replay of 1 repeats navigation. A replay of 0 drops the event if the collector is briefly absent. The store uses `Channel(capacity = BUFFERED)` and exposes `receiveAsFlow()`.

SwiftUI uses that flow through a cancellable collector ([ADR 0013](../decisions/0013-swift-state-bridge.md)). It does not poll `tryReceive()` on a frame loop. Frame draining is for a manual render loop, which this app does not have.

## Screen phase

A screen region that loads remote data uses one phase:

| Phase | UI shows |
|---|---|
| `Idle` | Nothing in flight |
| `Loading` | First-load progress, no content yet |
| `Refreshing` | Existing content plus a progress indicator |
| `Empty` | The successful empty result |
| `Content` | The successful body |
| `Failed` | The error and a retry action |

Refresh replaces `Content` with `Refreshing`, not with `Loading`, so the current list stays on screen.

Validation is separate from phase. Each field carries `Untouched`, `Valid`, or `Invalid(code)`. Codes are defined in [data mapping](data-mapping.md).

## Android and iOS

The shared state type has no Compose stability annotations. Those annotations belong to Compose and would couple iOS to a UI toolkit. Android can wrap a presentation value at the edge of the composable if a stability annotation is required.

The Android `ViewModel` obtains the store from bootstrap, exposes its `state` and effects, forwards `dispatch`, and calls `store.close()` from `onCleared`. iOS ownership, collection, and disposal are in [iOS store lifecycle](ios-store-lifecycle.md). A store shared by a tab lives with the tab owner, not with each pushed screen.
