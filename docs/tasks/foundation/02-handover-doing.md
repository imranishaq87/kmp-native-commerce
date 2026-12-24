# 02. Session handover

**Date:** 2026-12-24
**Status:** doing
**Parent:** foundation

## Completed

Repository review only. No source file changed. The iOS Keychain fix (`8b404ab`) from the previous session is on `main` and its CI run passed.

## Changed

- This handover.

## Git status

Branch `claude/nifty-keller-0vrr5f`, based on `81e24d1` from `main`. This handover is the only commit on top of it.

## Tests and builds

GitHub Actions run 51632246039 for `81e24d1`: `android` and `ios` jobs succeeded.

The Android SDK was not available in the review environment. The shared `commonMain` and `commonTest` sources were copied to a scratch JVM project and run there with `./gradlew test`: 39 existing tests passed, 0 failed. Probe tests in that copy reproduced the cart, signup, login-retry, and profile-name issues below. The probes are not in this repository.

Not run: `./gradlew allTests` and `:androidApp:assembleDebug` locally, `xcodebuild`, SwiftLint, Detekt, Ktlint, coverage, any device or simulator check.

## Known issues

Reproduced in the scratch JVM project:

- Concurrent cart commands lose lines. `CartRepositoryImpl` reads, clears, and rewrites the cart without a lock or transaction.
- Signup fails when the name contains a double quote. `MockAuthApi` builds JSON by string interpolation.
- After a failed login or signup, `canSubmit` stays false until a field is edited.
- Login overwrites an edited profile name with the email.

Found by reading the code, not run on a device:

- Android: placing an order, or opening an order link, before the Profile tab has been shown calls `navigate` on a controller with no graph, which throws.
- iOS: cart and order deep links are dropped. Both platforms ignore a link received while the tab shell is already open.
- iOS: `CheckoutView` and `OrdersView` close their store in `onDisappear`, against `docs/reference/ios-store-lifecycle.md`.
- Android: the cart, orders, and wishlist screens do not scroll.
- `SessionController.expire()` is never called, so a session does not expire while the app runs.

Carried over:

- Logout keeps the local cart and wishlist for the same shopper.
- The mock fixture always issues `user-1`. Isolation uses the stored profile email.
- HTTPS App Links are not registered. The app registers `kmpcommerce://`.
- A standalone iOS unit-test executable cannot open the Keychain (`errSecNotAvailable`). The app process can.
- Several store command handlers still let a thrown exception abort the process.

## Remaining

Owner decides which issues to fix. `docs/testing.md`, `docs/reference/delivery.md`, `docs/tasks.md`, and several roadmap task files describe an earlier state.

## Next starting point

Open `android/navigation/src/main/kotlin/dev/imranishaq/commerce/android/navigation/CommerceApp.kt` and fix the `profileNav.navigate` calls that run before the Profile graph exists.
