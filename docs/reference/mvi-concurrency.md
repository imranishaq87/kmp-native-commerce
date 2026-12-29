# MVI concurrency and restoration

Companion to [MVI](mvi.md).

## Scope

The store owns `CoroutineScope(SupervisorJob() + dispatcher.default)`. A failing command does not cancel the store. `close()` cancels that scope and closes the effect channel. Further `dispatch` calls are ignored.

Android forwards `close()` from `ViewModel.onCleared`. iOS forwards it from the owner that created the store, not from every `onDisappear`. Collection jobs in the UI are cancelled on disappear even if the store stays alive. See [iOS store lifecycle](ios-store-lifecycle.md).

There is no `GlobalScope` in production or test code.

## Dispatchers

| Work | Dispatcher |
|---|---|
| Reducer | Caller thread, inside the store mutex. The reducer does no I/O |
| Commands, JSON, mapping | `Dispatchers.Default` unless the command calls disk or network |
| Network, database, Keystore, Keychain | `Dispatchers.IO` |
| Android collection | Main, via lifecycle-aware collection |
| iOS collection | Main, via the Swift bridge |

`MviStore` takes its dispatcher as a constructor argument. Tests pass a test scheduler. Production code does not call `runBlocking`.

`CancellationException` is rethrown. It is not mapped to `Failed`.

## Single-flight and cancellation

Submit, place-order, and save commands are single-flight. The reducer emits the command only when the phase moves into `Loading`. A second tap while `Loading` reduces to the same state and an empty command list.

Search and typeahead keep one `Job` per operation key. A new query command cancels the previous job, waits out the debounce inside that job, then calls the repository. Leaving the screen cancels the job because the store scope is cancelled or the command observes its own `Job`.

Independent work uses different keys. Refreshing the catalog does not cancel a cart quantity update.

Read-modify-write on cart lines is guarded by the same store mutex around the reducer. The repository call itself is the command. The result intent carries the new cart. Two quantity taps serialize as two intents.

## Results

Command coroutines catch failure and dispatch `*Failed`. They catch cancellation, rethrow `CancellationException`, and dispatch `*Cancelled` only when the screen must leave `Loading` without showing an error. If the store is already closing, they do not dispatch.

## Restoration

> The `Saved` type described here is a design. No screen has one yet. Tabs and back stacks are restored on Android by Navigation Compose, and the checkout draft is kept in memory.

Restored values are navigation and in-progress form text. They are not the token, not the card number, and not a blob of the whole store.

A screen that restores state defines a `Saved` type listing those fields. The platform adapter writes it: `SavedStateHandle` on Android, scene storage for small values on iOS. Process death recreates the store, then calls `restore` before the first collection. Remote content reloads; it is not the thing being restored.

Tab identity and each tab's back stack are restored by the platform navigation libraries. The shared route values are what get saved.

## Effects while backgrounded

The channel buffers effects until a collector returns or `close()` drops what remains. Android collects effects in a lifecycle-aware effect that runs while the screen is at least started. iOS collects while the view is appeared. A navigation effect emitted during a brief stop is delivered once when collection resumes, because it stayed in the channel.

Related: [coroutines](coroutines.md), [navigation](navigation.md).
