<div align="center">

# KMP Native Commerce

**One shared Kotlin core. Two fully native shopping apps.**

A modular Kotlin Multiplatform e-commerce app with Jetpack Compose on Android and SwiftUI on iOS.

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-16%2B-000000?logo=apple&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
![SwiftUI](https://img.shields.io/badge/UI-SwiftUI-0A84FF?logo=swift&logoColor=white)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)
![Status](https://img.shields.io/badge/status-portfolio%20demo-0F6E56)

[Screenshots](docs/screenshots.md) · [Architecture](docs/architecture.md) · [Build guide](docs/development.md) · [Contributing](CONTRIBUTING.md)

<table>
  <tr>
    <th colspan="2">Android · Jetpack Compose</th>
    <th colspan="2">iOS · SwiftUI</th>
  </tr>
  <tr>
    <td><img src="docs/screenshots/android/home.jpg" width="190" alt="Android home screen with categories, a featured hoodie and a product grid"></td>
    <td><img src="docs/screenshots/android/product-details.jpg" width="190" alt="Android product screen with a photo, price and size options"></td>
    <td><img src="docs/screenshots/ios/home.jpg" width="190" alt="iOS home screen with categories, a featured hoodie and a product grid"></td>
    <td><img src="docs/screenshots/ios/product-details.jpg" width="190" alt="iOS product screen with a photo, price and size options"></td>
  </tr>
</table>

</div>

> [!IMPORTANT]
> This is a **demonstration and portfolio app**, not a production service. Products come from a public demo store, sign-in is an in-process fixture, and no payment is ever taken. [See what is real and what is simulated.](#what-is-real-and-what-is-simulated)

## Contents

[Why this project](#why-this-project) ·
[Features](#features) ·
[Screenshots](#screenshots) ·
[Architecture](#architecture) ·
[Modules](#modules) ·
[Sign-in and session](#sign-in-and-session) ·
[Data and the demo backend](#data-and-the-demo-backend) ·
[Navigation and links](#navigation-and-links) ·
[Security](#security) ·
[Getting started](#getting-started) ·
[Testing](#testing) ·
[Limitations](#known-limitations) ·
[Roadmap](#roadmap) ·
[License](#license)

## Why this project

Cross-platform apps often trade native feel for shared code. This project shares everything *below* the screen and nothing above it:

- **Shared once in Kotlin:** business rules, use cases, repositories, networking, database, session, and the state of every screen.
- **Built natively twice:** screens, navigation, and components, in Compose and in SwiftUI.
- **Boundaries the compiler enforces:** 53 Gradle modules. A feature cannot import another feature, and a screen cannot see a database, a DTO, or a repository implementation.
- **Predictable screens:** each screen is an MVI store with a pure reducer, so most behavior is testable without a device.

## Features

| Area | What works today, on both platforms |
|---|---|
| **Account** | Sign up, sign in, restored session, sign out |
| **Catalog** | Featured product, categories, paging, pull to refresh, photos |
| **Search** | By word, alone or inside a category |
| **Product** | Size and color options, price, stock |
| **Wishlist** | Saved on the device |
| **Cart** | Quantities, live stock check, sold-out and low-stock lines marked |
| **Checkout** | Address, standard or express delivery, second stock check, simulated order |
| **Orders** | History and details, saved on the device |
| **Profile** | Edit the display name |
| **Offline** | The first catalog page, cart, wishlist, and orders stay available |
| **Appearance** | Light and dark themes, system text size |
| **Deep links** | Product, cart, and order links, held until sign-in when needed |

### What is real and what is simulated

| Part | Status |
|---|---|
| Products, photos, categories, search, stock | **Live requests** to [mock.shop](https://mock.shop), Shopify's public demo store. No key needed |
| Token storage | **Real** Android Keystore and iOS Keychain code, holding a fixture token |
| Local database | **Real** SQLite, with migrations |
| Sign-up and sign-in | **Simulated** in the app. Any valid email with a password of 8 or more characters works, and no account is created |
| Payment | **Simulated.** There is no card form and no payment provider |
| Orders | The cart is checked against the demo store, then the order is saved **on the device only** |

## Screenshots

Captured from the running apps. The [full gallery](docs/screenshots.md) has 12 screens for each platform.

| | Catalog | Search | Wishlist | Cart |
|---|---|---|---|---|
| **Android** | <img src="docs/screenshots/android/catalog.jpg" width="170" alt="Android product catalog"> | <img src="docs/screenshots/android/search.jpg" width="170" alt="Android search results for hoodie"> | <img src="docs/screenshots/android/wishlist.jpg" width="170" alt="Android wishlist with three products"> | <img src="docs/screenshots/android/cart.jpg" width="170" alt="Android cart with two products"> |
| **iOS** | <img src="docs/screenshots/ios/catalog.jpg" width="170" alt="iOS product catalog filtered to Women"> | <img src="docs/screenshots/ios/search.jpg" width="170" alt="iOS search results for hoodie"> | <img src="docs/screenshots/ios/wishlist.jpg" width="170" alt="iOS wishlist with three products"> | <img src="docs/screenshots/ios/cart.jpg" width="170" alt="iOS cart with two products"> |

| | Checkout | Order | Profile | Dark theme |
|---|---|---|---|---|
| **Android** | <img src="docs/screenshots/android/checkout.jpg" width="170" alt="Android checkout with address and delivery choices"> | <img src="docs/screenshots/android/order-details.jpg" width="170" alt="Android placed order"> | <img src="docs/screenshots/android/profile.jpg" width="170" alt="Android profile"> | <img src="docs/screenshots/android/product-details-dark.jpg" width="170" alt="Android product screen in the dark theme"> |
| **iOS** | <img src="docs/screenshots/ios/checkout.jpg" width="170" alt="iOS checkout with address and delivery choices"> | <img src="docs/screenshots/ios/order-details.jpg" width="170" alt="iOS placed order"> | <img src="docs/screenshots/ios/profile.jpg" width="170" alt="iOS profile"> | <img src="docs/screenshots/ios/product-details-dark.jpg" width="170" alt="iOS product screen in the dark theme"> |

## Architecture

```mermaid
flowchart TB
  subgraph native["Native, written per platform"]
    direction LR
    android["Android<br/>Compose + Navigation"]
    ios["iOS<br/>SwiftUI + NavigationStack"]
  end
  subgraph shared["Shared Kotlin"]
    direction TB
    presenter["presenter<br/>MVI store per screen"]
    domain["domain<br/>use cases"]
    api["api<br/>repository interfaces"]
    data["data<br/>repositories, DTOs, mapping"]
  end
  subgraph sources["Sources"]
    direction LR
    shop["mock.shop<br/>GraphQL"]
    db[("SQLite")]
    vault["Keystore / Keychain"]
  end
  android -->|intents| presenter
  ios -->|intents| presenter
  presenter --> domain --> api
  data -.->|implements| api
  data --> shop
  data --> db
  data --> vault
```

A screen renders state and sends intents. A pure reducer decides the next state and which work to start. Use cases call repository interfaces, and only the composition root, `:bootstrap`, knows the implementations.

**Go deeper:** [diagrams and data flows](docs/architecture.md) · [17 decision records](docs/reference/decision-index.md) · [all documentation](docs/README.md)

### Tech stack

| Concern | Shared | Android | iOS |
|---|---|---|---|
| Language | Kotlin 2.4.21 | Kotlin | Swift |
| UI | none | Jetpack Compose, Material 3 | SwiftUI |
| Navigation | Route values, link parser | Navigation Compose | `TabView`, `NavigationStack` |
| Async and state | Coroutines, `StateFlow` | Lifecycle-aware collection | A small `StoreModel` bridge |
| Networking | Ktor 3 | OkHttp engine | Darwin engine |
| JSON | kotlinx.serialization | | |
| Database | SQLDelight 2 | Android driver | Native driver |
| Secure storage | `SecureTokenStore` | Keystore, AES-GCM | Keychain |
| Photos | none | Coil 3 | Built-in `URLSession` loader |
| Dependency injection | Koin 4, inside `:bootstrap` and `:data` | | |

## Modules

```text
core/          model · mvi · navigation · designsystem · security · network · database
feature/       auth · catalog · cart · wishlist · checkout · orders · profile
  └─ each:     model → api → domain → presenter,  data → api
bootstrap/     composition root, and the CommerceKit framework for iOS
android/       designsystem · navigation · feature/<name>   (Compose)
androidApp/    Android application
iosApp/        Xcode project   (SwiftUI)
build-logic/   Gradle convention plugins
```

Every feature has the same five shared layers and one Compose module. Features never depend on each other; the app shell passes values between them. See [what each layer may use](docs/reference/feature-layers.md) and [why each module exists](docs/reference/module-justification.md).

## Sign-in and session

1. The login screen sends an intent, and shared rules check the email and password.
2. The in-process fixture returns a one-hour demo token. **No password leaves the device or is stored by the app.**
3. The token goes to the Android Keystore-encrypted store or the iOS Keychain.
4. The session becomes `Authenticated`, and the shell swaps the login screens for the tabs.

At the next start the token is read back, and an expired one leads to sign-in. Signing out clears it. A different shopper signing in on the same device gets an empty cart, wishlist, and order list. [Full session flow.](docs/architecture.md#session-flow)

## Data and the demo backend

Catalog data comes from the Shopify Storefront API at mock.shop, through a small GraphQL client built on Ktor. Responses are mapped from DTOs to domain types inside `:data`, so a changed API stops there. Failures become one shared `AppError` type, and only reads are retried.

There are two ways to change the source, both described in [Store API](docs/reference/store-api.md):

- **Work offline:** a bundled fixture with 13 products replaces the network when `storeFixture` is set in `CommerceBootstrap.kt`.
- **Use another backend:** implement two small interfaces, `CatalogApi` and `OrderApi`.

## Navigation and links

Each platform owns its tabs and back stacks. Shared code owns only the route values and the link parser. A link opened while signed out waits, then opens after sign-in.

| Link | Opens |
|---|---|
| `kmpcommerce://app/product/7982904639510` | A product |
| `kmpcommerce://app/cart` | The cart |
| `kmpcommerce://app/orders/<order id>` | An order on this device |

## Security

- Tokens are kept in Keystore-encrypted storage or the Keychain, and never appear in screen state.
- The store API receives search words, product ids, and quantities. It never receives a name, email, address, or password.
- The unfinished checkout address is kept in memory only. Placed orders, with their address, are stored in the app's own unencrypted database.
- The repository contains no API keys or signing files.
- Android Release builds are shrunk with R8.

The sign-in fixture is **not** authentication. Read the [security design](docs/reference/security.md), and report problems as described in the [security policy](SECURITY.md).

## Getting started

You need **JDK 21** and **Android SDK Platform 37.1**. For iOS you also need an **Apple silicon Mac** with **Xcode 16 or later**; this version was built with Xcode 26.5. There are no API keys to configure.

```bash
git clone https://github.com/imranishaq87/kmp-native-commerce.git
cd kmp-native-commerce
```

Tell Gradle where the Android SDK is, with `ANDROID_HOME` or a `local.properties` file. The iOS build needs this too. Opening the project in Android Studio creates the file for you.

**Android:** run the `androidApp` configuration in Android Studio, or:

```bash
./gradlew :androidApp:installDebug
```

**iOS:** open `iosApp/iosApp.xcodeproj` in Xcode, choose a simulator, and run the `iosApp` scheme. Xcode builds the shared Kotlin framework by itself.

Then sign in with any email, such as `demo.shopper@example.com`, and any password of 8 or more characters.

[The build guide](docs/development.md) covers every command, configuration, and common setup problems.

## Testing

```bash
./gradlew allTests testAndroidHostTest
```

The suite has 87 shared tests that run on both the JVM and the iOS simulator, plus 5 that run on iOS against a real SQLite database. They cover the store, reducers, money and cart rules, API mapping, links, session rules, and a migration.

There are no automated UI tests yet, and screens were checked by hand. GitHub Actions is configured in [`ci.yml`](.github/workflows/ci.yml) but currently **switched off**, so checks are run locally. [Exact coverage, by area.](docs/testing.md)

## Known limitations

- No real accounts, payments, or server-side orders.
- An expired session is noticed at the next start, not while the app is open.
- Sizes are chosen per cart line, but the wishlist saves the product without them.
- On iOS, text can be cut short when a field is left within milliseconds of very fast input. It was seen only with automated typing.
- Only `kmpcommerce://` links work. `https://` links are parsed but not registered with either system.
- English only. Tablets, physical devices, iOS 16, and screen readers have not been tested.
- The demo store belongs to Shopify and can change or stop.

The complete list is in the [handover notes](docs/tasks/foundation/02-handover-doing.md#known-issues).

## Roadmap

Planned, **not implemented**:

- Handling a session that expires while the app is open
- Automated UI tests on both platforms
- Tests for the wishlist, orders, and profile stores
- Accessibility review with TalkBack and VoiceOver
- Tablet and iPad layouts
- Signed release builds

Finished phases are in the [project roadmap](docs/roadmap.md).

## Contributing

Bug reports and suggestions are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first.

## License

Copyright 2026 Muhammad Imran Ishaq. Licensed under the [Apache License 2.0](LICENSE). You may use, change, and share the code, also commercially, if you keep the license and the [notice](NOTICE) and say what you changed. It comes without warranty.

Libraries keep their own licenses, listed in [third-party notices](docs/third-party.md). Product photos and descriptions shown in the screenshots come from Shopify's mock.shop demo store and are **not** covered by this license, so replace them before you reuse the images. This project is not affiliated with Shopify.

---

<div align="center">

Built by **Muhammad Imran Ishaq** · [@imranishaq87](https://github.com/imranishaq87)

</div>
