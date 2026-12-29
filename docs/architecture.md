# Architecture

KMP Native Commerce shares business rules, use cases, repositories, and screen state in Kotlin. Android renders that state with Jetpack Compose. iOS renders it with SwiftUI.

This page explains the system as it is built today. The reference pages it links to hold the detailed rules.

1. [System overview](#system-overview)
2. [Modules](#modules)
3. [Shared and platform responsibilities](#shared-and-platform-responsibilities)
4. [MVI data flow](#mvi-data-flow)
5. [Networking and repositories](#networking-and-repositories)
6. [Session flow](#session-flow)
7. [Navigation and deep links](#navigation-and-deep-links)
8. [Checkout](#checkout)
9. [Security](#security)
10. [Decisions and open topics](#decisions-and-open-topics)

## System overview

```mermaid
flowchart TB
  subgraph apps["Native apps"]
    androidApp["androidApp<br/>Compose screens<br/>Navigation Compose"]
    iosApp["iosApp<br/>SwiftUI screens<br/>TabView + NavigationStack"]
  end

  boot["bootstrap<br/>composition root<br/>exported to iOS as CommerceKit"]

  subgraph features["Seven shared features"]
    presenter["presenter"]
    domain["domain"]
    api["api"]
    data["data"]
  end

  subgraph core["Shared core"]
    network["core:network"]
    database["core:database"]
    security["core:security"]
  end

  shop["mock.shop GraphQL"]
  fixture["In-process sign-in fixture"]
  sqlite[("SQLite")]
  vault["Keystore / Keychain"]

  androidApp --> boot
  iosApp --> boot
  boot -->|creates stores| presenter
  boot -->|binds| data
  presenter --> domain --> api
  data -.->|implements| api
  data --> network --> shop
  data --> fixture
  data --> database --> sqlite
  data --> security --> vault
```

Three ideas shape it:

- **The screen is a thin layer.** It renders one state object and sends intents.
- **Interfaces point inward.** `:domain` and `:data` both depend on `:api`, and never on each other.
- **One place knows everything.** Only `:bootstrap` wires implementations to interfaces. See [bootstrap](reference/bootstrap.md).

## Modules

There are 53 Gradle modules: 7 core, 35 shared feature layers, `:bootstrap`, 9 Android libraries, and `:androidApp`. The iOS app is an Xcode project.

This graph shows the real project dependencies for one feature. All seven features follow the same shape. Arrows point at the module that is depended on. Links that another path already implies are left out.

```mermaid
flowchart TD
  app["androidApp"] --> shell["android:navigation"]
  app --> boot["bootstrap"]
  shell --> ui["android:feature:cart"]
  shell --> nav["core:navigation"]
  ui --> theme["android:designsystem"]
  ui --> boot
  ui --> presenter["feature:cart:presenter"]
  theme --> tokens["core:designsystem"]
  boot --> presenter
  boot --> data["feature:cart:data"]
  presenter --> domain["feature:cart:domain"]
  presenter --> mvi["core:mvi"]
  presenter --> nav
  domain --> api["feature:cart:api"]
  data --> api
  data --> net["core:network"]
  data --> db["core:database"]
  api --> model["feature:cart:model"]
  model --> coremodel["core:model"]
  nav --> sec["core:security"]
```

Two differences between features:

- The `:data` modules of auth, catalog, and checkout also use `:core:security`, for the session or its clock.
- `:android:navigation` also reads the presenters of cart and wishlist, because the shell shows the cart badge and passes a product from the catalog to them.

**No feature depends on another feature.** Two kinds of cooperation still exist, and both go through a neutral place:

| Need | How it works |
|---|---|
| Add a catalog product to the cart | The catalog emits an effect with a snapshot. The app shell sends it to the cart as an intent |
| Cart and checkout need stock levels | They use the `StockSource` interface in `:core:model`. The catalog implements it, and `:bootstrap` connects them |

Details: [module inventory](reference/module-inventory.md), [why each module exists](reference/module-justification.md), [feature layers](reference/feature-layers.md), [dependency rules](reference/dependency-graph.md).

## Shared and platform responsibilities

| Concern | Shared Kotlin | Android | iOS |
|---|---|---|---|
| Business rules, use cases | ✅ | | |
| Repositories, mapping, retry rules | ✅ | | |
| Screen state and validation | ✅ MVI stores | | |
| Route values and link parsing | ✅ | | |
| Colors, spacing, type sizes | ✅ as values | Mapped to a Compose theme | Mapped to SwiftUI styles |
| Screens and components | | Compose | SwiftUI |
| Tabs, back stacks, gestures | | Navigation Compose | `TabView`, `NavigationStack` |
| Store lifetime | | `ViewModel` | `StoreModel`, held by `@StateObject` |
| HTTP engine | | OkHttp | Darwin |
| Database driver | | Android SQLite | Native SQLite |
| Token protection | Interface and rules | Keystore, AES-GCM | Keychain |
| Photo loading | | Coil | `URLSession` |
| Text, dates, and currency format | Codes and values only | String resources | String Catalog |

More in [shared and platform boundaries](reference/shared-platform.md).

## MVI data flow

Every screen has a store with the same contract. `MviStore` in `:core:mvi` implements it.

```mermaid
sequenceDiagram
  actor Shopper
  participant Screen as Screen (Compose or SwiftUI)
  participant Store as MviStore
  participant Reducer as Reducer (pure)
  participant Handler as Command handler
  participant UseCase as Use case

  Shopper->>Screen: taps Sign in
  Screen->>Store: dispatch(intent)
  Store->>Reducer: reduce(state, intent)
  Reducer-->>Store: new state, commands, effects
  Store-->>Screen: state shows progress
  Store->>Handler: run command
  Handler->>UseCase: login(email, password)
  UseCase-->>Handler: result
  Handler->>Store: dispatch(result intent)
  Store->>Reducer: reduce(state, result)
  Reducer-->>Store: new state
  Store-->>Screen: final state
```

- **State** is one immutable object. A `StateFlow` always holds the latest.
- **Commands** are work the reducer asks for. It never calls a repository itself, so tests need no fakes or coroutines.
- **Effects** happen once, such as "open this product". They wait in a channel until the screen collects them.
- Intents are processed one at a time, in order. A new search replaces the running one, because both use the same operation key.
- `close()` ends the store and drops late results.

On iOS, `StoreModel` turns the `StateFlow` into a SwiftUI `@Published` value and closes the store when the screen's identity ends. On Android a `ViewModel` does that job.

More in [MVI](reference/mvi.md), [concurrency](reference/mvi-concurrency.md), and [iOS store lifecycle](reference/ios-store-lifecycle.md).

## Networking and repositories

This is what happens when the catalog loads its first page:

```mermaid
flowchart TD
  start["LoadCatalogPageUseCase"] --> repo["CatalogRepository"]
  repo --> choice{"storeFixture set?"}
  choice -->|"no, the default"| shop["ShopCatalogApi<br/>GraphQL over Ktor"]
  choice -->|yes| fixture["MockCatalogApi<br/>bundled products"]
  shop --> result{"Success?"}
  fixture --> result
  result -->|yes| map["Map DTOs to domain products"]
  map --> save[("Save the first unfiltered page")]
  map --> fresh["Products, marked as fresh"]
  result -->|no| cached{"First unfiltered page<br/>already saved?"}
  cached -->|yes| old["Saved products, marked as cached"]
  cached -->|no| error["AppError"]
```

The API choice is made once, in the feature's dependency registration, not on every call.

| Rule | Where |
|---|---|
| A timeout or a 503 is retried twice, after 200 ms and 400 ms, for reads only | `runApiCall` in `:core:network` |
| The order check is never repeated, because the first attempt may have worked | `GraphQlClient.mutate` |
| GraphQL errors inside a 200 response still become failures | `GraphQlClient` |
| DTOs are `internal` to `:data` | Kotlin visibility |
| Money is whole minor units with a currency code | `Money` in `:core:model` |

What is stored on the device, in SQLDelight: the first catalog page, cart lines, wishlist items, placed orders with their lines, and one profile row. The schema is at version 3, with two migrations.

More in [store API](reference/store-api.md), [mock API](reference/mock-api.md), and [data mapping](reference/data-mapping.md).

## Session flow

```mermaid
stateDiagram-v2
  [*] --> Restoring: app starts
  Restoring --> Authenticated: valid token found
  Restoring --> Anonymous: no token, or it cannot be read
  Restoring --> Expired: token is past its time
  Anonymous --> Authenticated: sign in or sign up
  Expired --> Authenticated: sign in or sign up
  Authenticated --> Anonymous: sign out
```

`SessionController` owns this state, and the token itself is never part of it. Each app shell watches the state and shows a loader, the sign-in screens, or the tabs.

Signing in does the following, in order:

1. Shared rules check the email format and the password length.
2. The [sign-in fixture](reference/mock-api.md) accepts any valid pair and returns `mock.access.success`, valid for one hour. Nothing is sent over the network.
3. If the email differs from the last shopper's, the cart, wishlist, and orders on the device are cleared.
4. The token is saved in secure storage, and the profile is saved in the database.

> [!NOTE]
> `SessionController.expire()` exists for a server that answers 401, but nothing calls it yet. A token that runs out while the app is open is noticed at the next start.

More in [auth boundary](reference/auth-boundary.md).

## Navigation and deep links

Each platform owns four tabs, Home, Wishlist, Cart, and Profile, with one back stack each. Presenters never receive a navigation controller. They emit an effect, and the shell opens the screen.

```mermaid
flowchart TD
  link["kmpcommerce:// link"] --> open["CommerceBootstrap.openLink"]
  open --> parse{"parseDeepLink"}
  parse -->|unknown| ignore["Ignored"]
  parse -->|known route| pending["PendingRoute keeps the newest"]
  pending --> signed{"Tab shell on screen?"}
  signed -->|"no, signed out"| wait["Waits for sign-in"]
  wait --> shell
  signed -->|yes| shell["Shell takes the route"]
  shell --> show["Selects the tab and opens the screen"]
```

The signed-in tabs are the only place that takes a pending route, so a link can never open a private screen before sign-in.

`https://commerce.imranishaq.dev` links are understood by the parser but not registered with Android or iOS. The shared `guard()` function is tested but not used by the shells, which switch on the session state instead.

More in [navigation](reference/navigation.md).

## Checkout

```mermaid
sequenceDiagram
  actor Shopper
  participant Checkout as Checkout store
  participant Repo as Checkout repository
  participant Shop as mock.shop
  participant DB as SQLite

  Shopper->>Checkout: Place order
  Checkout->>Repo: address and delivery choice
  Repo->>Shop: read stock
  alt Stock is short or unreadable
    Repo-->>Checkout: refused, cart unchanged
  else Stock is enough
    Repo->>Shop: cartCreate with variant ids and quantities
    Shop-->>Repo: accepted
    Repo->>DB: save the order and empty the cart
    Repo-->>Checkout: order id
    Checkout-->>Shopper: opens the order
  end
```

No payment step exists, and the demo store neither reserves stock nor keeps the order.

## Security

| Topic | Design |
|---|---|
| Access token, Android | AES-GCM with a key held by the Android Keystore. Only ciphertext is in app preferences |
| Access token, iOS | Keychain item, readable only while the device is unlocked, and only on this device |
| Password | Checked and passed to the fixture. Never stored or logged |
| Unfinished address | Memory only. Forgotten after an order or when the session ends |
| Placed orders | Stored with their address in the app's own database, which is not encrypted |
| Network | HTTPS only. No personal details are sent to the store API |

A real product needs a server that authenticates, prices, and authorizes. The app cannot do that for itself. Read the full [security design](reference/security.md).

## Decisions and open topics

Seventeen [decision records](reference/decision-index.md) explain the main choices.

| Open topic | Status |
|---|---|
| Brand font | System fonts are used |
| Queued checkout while offline | Not built. It needs a server that can detect repeated orders |
| Application id and link host | Provisional values in `gradle.properties` |

## Related

- [Build and development guide](development.md)
- [Testing](testing.md)
- [Roadmap](roadmap.md)
