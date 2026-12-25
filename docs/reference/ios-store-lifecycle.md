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

`StoreModel` in `iosApp/Bridge` is the owner. A screen holds it with `@StateObject`, so it is created once for that screen's identity and released when the screen leaves its stack.

- `init` reads the current `StateFlow` value, then starts one collector for state and one for effects. Both deliver on the main queue.
- Collection runs for as long as the owner exists, including while the screen is covered or its tab is not selected.
- `deinit` cancels both collectors and calls `store.close()`.
- `onDisappear` does neither. SwiftUI also calls it for a tab change and for a push on the same stack.

The view reads `model.state`, calls `model.send(intent)`, and handles effects with `onReceive(model.effects)`.

## Cancellation

Cancelling collection stops the Swift task. It does not cancel an in-flight login, search, or page load. Those commands belong to the store scope.

A command is cancelled when:

- a newer command with the same operation key replaces it, such as a new search
- the owner calls `store.close()`

`close()` cancels the store scope, closes the effect channel, and ignores later `dispatch` calls. A late result must not write state after `close()`.

## Disposal

`StoreModel.deinit` calls `store.close()`. It runs when the auth flow ends, a route is popped, or logout removes the tab shell. `close()` is idempotent.

Do not close a store from `onDisappear`. Do not keep a closed store and call `dispatch` on it. Create a new store from the factory if that screen is shown again.

A closure handed to UIKit can outlive its screen. UIKit keeps the pull-to-refresh control after logout, for example. Such a closure captures the model weakly and does not capture the view. Otherwise the store stays open.

## Restoration

If the screen declares a `Saved` type, the owner restores it after the factory returns and before the first collection. Remote content reloads. See [MVI concurrency](mvi-concurrency.md).

## Android contrast

Android uses the same store. The `ViewModel` is the owner. Collection follows the Android lifecycle. `onCleared` calls `store.close()`. A configuration change keeps the `ViewModel`, so the store stays open while collectors restart. That matches the iOS rule: stopping collection is not the same act as closing the store.
