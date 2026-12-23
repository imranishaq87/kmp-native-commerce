# iOS store lifecycle

SwiftUI renders shared state. It does not own business work. The shared store owns the state machine, the command scope, and `close()`. The Swift owner decides when that store is created and when it is closed.

The collector that turns `StateFlow` into Swift values is still [ADR 0013](../decisions/0013-swift-state-bridge.md). This page defines ownership and lifetime. It does not choose that library.

## Who owns a store

| Store | Owner | Created | Closed |
|---|---|---|---|
| Session observation | App root | After `bootstrap.start()` | App shutdown |
| Login and signup | Auth flow owner, outside the tab shell | When the auth flow appears | When the auth flow leaves, including after a successful login |
| Catalog list, wishlist, cart, profile | The tab that roots that screen | When the tab shell is created | When the tab shell is destroyed, including logout |
| Product details, checkout, order details | The pushed screen's owner | When that route is pushed | When that route is popped |

A pushed screen does not close the tab's store. Switching tabs does not close the other tabs' stores. Logout closes every tab store and the auth store, then the shell shows login.

The owner obtains the store from the bootstrap factory. A SwiftUI view does not construct use cases.

## Collection

The container view starts two collectors when it appears: one for state, one for effects. Both deliver on the main queue. The content view receives the latest state and a closure that calls `dispatch`.

Collection is separate from store lifetime:

- `onAppear` starts collection if it is not already running.
- `onDisappear` cancels collection. It does not call `store.close()`.
- `onDisappear` also runs when SwiftUI covers a view, including a push on the same stack. Closing the store there would drop the catalog list while product details is open.

When the view appears again, collection starts again and immediately receives the current `StateFlow` value. Missed intermediate states are acceptable because state is conflated. Effects that arrived while collection was stopped stay in the channel and are delivered once when collection resumes.

## Cancellation

Cancelling collection stops the Swift task. It does not cancel an in-flight login, search, or page load. Those commands belong to the store scope.

A command is cancelled when:

- a newer command with the same operation key replaces it, such as a new search
- the owner calls `store.close()`

`close()` cancels the store scope, closes the effect channel, and ignores later `dispatch` calls. A late result must not write state after `close()`.

## Disposal

The owner calls `store.close()` from its teardown: the auth flow ending, a route being popped, logout, or app shutdown. `close()` is idempotent. After `close()`, the owner drops its reference.

`deinit` of the owner is the backstop if teardown was skipped. Collection tasks must already be cancelled so they do not outlive the view.

Do not close a store from `onDisappear`. Do not keep a closed store and call `dispatch` on it. Create a new store from the factory if that screen is shown again.

## Restoration

If the screen declares a `Saved` type, the owner restores it after the factory returns and before the first collection. Remote content reloads. See [MVI concurrency](mvi-concurrency.md).

## Android contrast

Android uses the same store. The `ViewModel` is the owner. Collection follows the Android lifecycle. `onCleared` calls `store.close()`. A configuration change keeps the `ViewModel`, so the store stays open while collectors restart. That matches the iOS rule: stopping collection is not the same act as closing the store.
