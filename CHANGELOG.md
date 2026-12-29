# Changelog

Notable changes to this project. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [0.1.0](https://github.com/imranishaq87/kmp-native-commerce/releases/tag/v0.1.0) - 2026-12-29

The first public release. See the [release notes](docs/releases/0.1.0.md).

### Added

- Shared Kotlin core with an MVI store, seven features, and one composition root
- Native Android app in Jetpack Compose and native iOS app in SwiftUI
- Sign-up, sign-in, restored session, and sign-out against an in-process fixture, with tokens in the Android Keystore or iOS Keychain
- Catalog, categories, search, paging, and product photos from the mock.shop demo store
- Size and color options through the cart, checkout, and orders
- Wishlist, cart, simulated checkout with two delivery options, order history, and profile
- Stock checks in the cart and before an order is placed
- Saved first catalog page for starts without a connection, and photos that retry
- Deep links for products, the cart, and orders
- Light and dark themes
- R8 code and resource shrinking for Android Release builds
- Public documentation, screenshots, and contribution files
- Apache License 2.0

### Fixed

- iOS text fields and search could lose the last letters after very fast input

### Known issues

- See [known limitations](README.md#known-limitations).
