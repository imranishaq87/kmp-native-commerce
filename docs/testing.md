# Testing

`./gradlew allTests` runs the shared tests. `./gradlew testAndroidHostTest` runs them on the JVM only, and `./gradlew iosSimulatorArm64Test` on the iOS simulator only. As of 2026-12-29 there are 87 shared tests, plus 5 that run on iOS only because they open a real SQLite database. This page does not claim a coverage figure.

The strategy, including what each module must test, is [testing strategy](reference/testing-strategy.md).

| Area | Current state |
|---|---|
| Money, cart rules, and MVI store | Tested |
| Login, catalog, product, cart, and checkout reducers | Tested |
| Store API mapping, paging, stock, order check, and GraphQL errors, from sample responses | Tested |
| Catalog fixture and variant mapping | Tested |
| Link parser, guard, and pending route | Tested |
| Session and token policy | Tested |
| Migration 2, an order with variants, and an order refused for stock, on a real database | Tested on iOS |
| Migration 1 and the other repositories | No automated tests |
| Wishlist, orders, and profile stores | No automated tests |
| Android and iOS screens | No automated tests. Checked by hand |
| CI | Off by the owner's choice since 2026-12-25. `.github/workflows/ci.yml` stays in the repository, and `gh workflow enable CI` turns it on |

## Last full run

On 2026-12-29, from a fresh clone of `f5829dd` without `local.properties`, on macOS with JDK 21 and Xcode 26.5:

| Command | Result |
|---|---|
| `./gradlew allTests testAndroidHostTest :androidApp:assembleDebug` | Successful. 87 JVM and 92 iOS simulator tests, 0 failed, 0 skipped |
| `./gradlew :androidApp:assembleRelease` | Successful. 2.1 MB, unsigned |
| `xcodebuild` with the arguments used by CI | Succeeded |

Before a merge, run `./gradlew allTests testAndroidHostTest :androidApp:assembleDebug` and build the `iosApp` scheme in Xcode.
