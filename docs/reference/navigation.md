# Navigation

Shared code decides which route value is legal. Android and iOS own the widgets and the back stacks. See [ADR 0002](../decisions/0002-native-navigation-shells.md).

## Tabs

Four tabs, each with its own stack:

| Tab | Root route | Stack owns |
|---|---|---|
| Home | Catalog home | Product details |
| Wishlist | Wishlist | Product details |
| Cart | Cart | Checkout |
| Profile | Profile | Orders, order details, settings content inside profile |

Login and signup sit outside the tab shell. Selecting a tab saves that tab's stack. Switching away does not clear it.

Android uses one activity, a bottom bar, and one `NavHost` with a nested graph per tab. Changing tab saves the current graph's stack and restores the next one, so no tab can be navigated before its graph exists. Product details and checkout hide the bar on both platforms, because their own action sits at the bottom edge. iOS uses `TabView` and a `NavigationStack` per tab. The system back gesture pops the current tab's stack. At a tab root, back leaves the activity or the app according to the platform convention.

Logout clears every tab stack and shows login. The user cannot press back into a signed-in screen.

## Route values

`:core:navigation` defines a sealed route set. Identifiers inside routes use the shared typed ids. The deep-link parser accepts the `kmpcommerce://` scheme and `https://commerce.imranishaq.dev` paths:

| Path | Route |
|---|---|
| `/product/{id}` | Product details |
| `/orders/{id}` | Order details |
| `/cart` | Cart tab root |

Unknown paths produce `Unrecognized`. The parser is pure and unit-tested. The Android activity and iOS `onOpenURL` both pass the raw link to `CommerceBootstrap.openLink`.

The host `commerce.imranishaq.dev` is provisional with [ADR 0014](../decisions/0014-application-identity.md).

## Guards

A route is either `Public` or `RequiresSession`. Public routes are login, signup, and the legal screens. Everything in the tab shell requires a session.

`guard()` is a function of `(route, SessionState) -> Decision`. It is tested, but **the shells do not call it today**. They switch on the session state, which gives the same result, because the tabs exist only while the session is authenticated.

| Session | Protected route | Decision |
|---|---|---|
| `Authenticated` | any protected | `Open` |
| `Anonymous` or `Expired` | protected | `RedirectToLogin`, keeping the route as `pending` |
| any | public | `Open` |

`openLink` parses the link and stores the route as `pending`. The tab shell exists only while the session is authenticated. It collects `pendingRoutes()`, calls `consumePending()`, and opens the route. The iOS shell listens in `onAppear` and stops in `onDisappear`, so a shell that was logged out cannot take the next link. A link therefore opens at once when the app is signed in, and after login when it is not.

After an order is placed, the shell removes checkout from the Cart stack, selects Profile, and opens the order.

Feature presenters return route effects such as `OpenProduct(id)`. They do not receive a navigation controller. The shell performs the push on the active tab.

## Restoration

The platform saves the selected tab and each stack. See [MVI concurrency](mvi-concurrency.md).

## Tests

Parser, guard, and pending-route tests are in `:core:navigation`. There are no automated tests of the Android or iOS shells yet.
