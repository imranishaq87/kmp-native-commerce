# KMP Native Commerce

E-commerce starter template by Muhammad Imran Ishaq. Shared business logic lives in Kotlin Multiplatform. Android uses Jetpack Compose. iOS uses SwiftUI.

The catalog, login, cart, checkout, and orders run against an in-process mock API fixture. There is no backend.

## What the app does

- Sign up, log in, restore a session, and log out
- Browse a 24-product catalog with bundled images, categories, search, sale prices, ratings, and stock
- Save products to a wishlist and change cart quantities
- Check out with an address and a delivery option, then review the simulated order
- Follow the system light or dark theme and text size
- Edit the profile name
- Open `kmpcommerce://` links for a product, the cart, or an order

Any valid email and a password of at least 8 characters succeed against the mock fixture. Tokens are stored in Android Keystore and iOS Keychain.

## Requirements

- JDK 21
- Android SDK with compile SDK 37
- Xcode, for the iOS app

Create `local.properties` with your Android SDK path. That file stays untracked.

## Build and run

Android:

```bash
./gradlew :androidApp:assembleDebug
```

Install `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.

iOS: open `iosApp/iosApp.xcodeproj` and run the `iosApp` scheme on a simulator.

Tests:

```bash
./gradlew allTests
```

## Documentation

- [User guide](docs/reference/user-guide.md)
- [Architecture](docs/architecture.md)
- [Documentation index](docs/README.md)

## License

No license file is in the repository yet.
