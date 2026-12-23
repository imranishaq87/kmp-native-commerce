# 02. Session handover

**Date:** 2026-12-23
**Status:** doing
**Parent:** foundation

## Completed

Tasks 005 through 010 remain implemented. Task 011 local validation ran. The session shell now waits on restore. Logout still keeps cart and wishlist for the same shopper. A later login with a different email clears cart, wishlist, and local orders. The workflow file covers shared tests, Android compilation, and iOS simulator compilation. It has not been pushed, so there is no GitHub Actions run URL.

## Changed

- `SessionState.Restoring` and a loading shell on Android and iOS
- Guard treats `Restoring` as a pending protected route
- Different-email login clears cart, wishlist, and local orders
- `.gitignore` keeps `gradle/wrapper/gradle-wrapper.jar` trackable
- `.github/workflows/ci.yml` runs `allTests`, `:androidApp:assembleDebug`, and `xcodebuild` for the iOS simulator

## Git status

Branch `main`, up to date with `origin/main`. Nothing was committed. Modified: `.gitignore`, `README.md`. Untracked: the application tree, docs, Gradle wrapper, and `.github/`. `local.properties` exists and is ignored. Build directories are ignored.

## Tests and builds

```text
./gradlew allTests :androidApp:assembleDebug
BUILD SUCCESSFUL
```

78 unit tests across Android host and iOS simulator, 0 failures.

```text
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' -configuration Debug build CODE_SIGNING_ALLOWED=NO
BUILD SUCCEEDED
```

Not run: SwiftLint (`swiftlint` is not installed), Detekt, Ktlint, coverage, instrumented Keystore/Keychain tests, Compose UI tests, XCTest UI tests, `xcodebuild test` (the Xcode project has no test target), GitHub Actions.

## Known issues

- Logout keeps the local cart and wishlist for the same shopper.
- The mock fixture always issues `user-1`. Isolation uses the stored profile email.
- HTTPS App Links are not registered. The app registers `kmpcommerce://`.
- Task 011 has no remote CI run.
- README and the user guide still describe the earlier skeleton.

## Remaining

Owner review. Do not commit or push unless asked.

## Next starting point

Open `.github/workflows/ci.yml` if the owner wants the workflow pushed and a run URL recorded.
