# Third-party notices

This project's own code is under the [Apache License 2.0](../LICENSE). This page covers what comes from others.

The repository contains no copied library source. Gradle downloads the libraries below when you build, and each keeps its own license. The licenses were read from the published package metadata on 2026-12-29.

| Library | Used for | License |
|---|---|---|
| Kotlin, kotlinx.coroutines, kotlinx.serialization | Language, async work, JSON | Apache-2.0 |
| Ktor | HTTP client | Apache-2.0 |
| OkHttp | HTTP engine on Android | Apache-2.0 |
| Koin | Dependency injection | Apache-2.0 |
| SQLDelight | Database | Apache-2.0 |
| Coil | Photos on Android | Apache-2.0 |
| AndroidX, Jetpack Compose, Material 3 | Android UI | Apache-2.0 |
| Gradle wrapper, committed as `gradle-wrapper.jar` | Build | Apache-2.0 |

This list covers the direct dependencies. An app you publish must also show the notices of the libraries it contains.

## Images and services

| Item | Source |
|---|---|
| App icon, product drawings, and Android icons | Drawn by [`generate_artwork.py`](../tools/generate_artwork.py) in this repository |
| iOS interface icons | Apple SF Symbols, supplied by the system and subject to Apple's terms |
| Product photos, names, and descriptions, in the app and in `docs/screenshots` | Shopify's [mock.shop](https://mock.shop) demo store. They belong to their owners. No separate license for them was found, so do not reuse them |

This project is not affiliated with or endorsed by Shopify, Google, Apple, or JetBrains. Their names are used only to describe what the project works with.
