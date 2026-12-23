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

Android uses one activity, a bottom bar, and one back stack per tab. iOS uses `TabView` and a `NavigationStack` per tab. The system back gesture pops the current tab's stack. At a tab root, back leaves the activity or the app according to the platform convention.

Logout clears every tab stack and shows login. The user cannot press back into a signed-in screen.

## Route values

`:core:navigation` defines a sealed route set. Identifiers inside routes use the shared typed ids. The deep-link parser accepts the `kmpcommerce://` scheme and `https://commerce.imranishaq.dev` paths:

| Path | Route |
|---|---|
| `/product/{id}` | Product details |
| `/orders/{id}` | Order details |
| `/cart` | Cart tab root |

Unknown paths produce `Unrecognized`. The parser is pure and unit-tested. Android intent filters and iOS `onOpenURL` both call it.

The host `commerce.imranishaq.dev` is provisional with [ADR 0014](../decisions/0014-application-identity.md).

## Guards

A route is either `Public` or `RequiresSession`. Public routes are login, signup, and the legal screens. Everything in the tab shell requires a session.

The guard is a function of `(route, SessionState) -> Decision`:

| Session | Protected route | Decision |
|---|---|---|
| `Authenticated` | any protected | `Open` |
| `Anonymous` or `Expired` | protected | `RedirectToLogin`, keeping the route as `pending` |
| any | public | `Open` |

After a successful login, the shell opens `pending` once and clears it. The redirect is an effect from the session observer in the shell, not a field the feature screen watches.

Feature presenters return route effects such as `OpenProduct(id)`. They do not receive a navigation controller. The shell performs the push on the active tab.

## Restoration

The platform saves the selected tab and each stack. See [MVI concurrency](mvi-concurrency.md).

## Tests

Parser and guard tests run on the JVM in phase 5. Android navigation tests check tab isolation, back from a details screen, logout clearing stacks, and a product deep link. iOS tests cover the same behaviors through the Swift shell once that shell exists.
