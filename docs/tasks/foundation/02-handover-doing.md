# 02. Session handover

**Date:** 2026-12-24
**Status:** doing
**Parent:** foundation

## Completed

The iOS simulator crash on Sign in is fixed. Login writes the access token to the Keychain, the catalog opens, and a relaunch restores the session. The diagnostic auto-login used during reproduction is removed.

## Changed

- `core/security/src/iosMain/kotlin/dev/imranishaq/commerce/core/security/PlatformSecureTokenStore.ios.kt` builds a Core Foundation dictionary for Keychain queries. A Kotlin `Map` cast to `CFDictionaryRef` threw `ClassCastException` on save, and Kotlin/Native aborted the process.

## Git status

Branch `main`, tracking `origin/main`, HEAD `8043702`. Nothing was committed. Modified: `core/security/src/iosMain/kotlin/dev/imranishaq/commerce/core/security/PlatformSecureTokenStore.ios.kt`. `docs/tasks/foundation/02-handover-doing.md` is updated in this session and is already tracked.

## Tests and builds

```text
./gradlew :core:security:iosSimulatorArm64Test
BUILD SUCCESSFUL
```

6 unit tests, 0 failures.

```text
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,id=5A15561D-4EFB-4C32-8289-6E4CD062BF21' -configuration Debug build
BUILD SUCCEEDED
```

Simulator check on iPhone 17 iOS 26.5: fresh install, fixture login, catalog, product details, add to cart, terminate, relaunch restored Catalog.

Not run: `./gradlew allTests`, `:androidApp:assembleDebug`, SwiftLint, Detekt, Ktlint, coverage, instrumented Keystore/Keychain tests, Compose UI tests, XCTest UI tests, `xcodebuild test` (the Xcode project has no test target), GitHub Actions.

## Known issues

- Logout keeps the local cart and wishlist for the same shopper.
- The mock fixture always issues `user-1`. Isolation uses the stored profile email.
- HTTPS App Links are not registered. The app registers `kmpcommerce://`.
- A standalone iOS unit-test executable cannot open the Keychain (`errSecNotAvailable`). The app process can.
- Several store command handlers still let a thrown exception abort the iOS process.

## Remaining

The owner asked to push the Keychain fix. After the push, confirm `origin/main` matches the new commit.

## Next starting point

Open `core/security/src/iosMain/kotlin/dev/imranishaq/commerce/core/security/PlatformSecureTokenStore.ios.kt` and confirm the Keychain query helpers, then run the iOS app on the simulator if another login pass is needed.
