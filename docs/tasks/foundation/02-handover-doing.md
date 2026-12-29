# 02. Session handover

**Date:** 2026-12-29
**Status:** doing
**Parent:** foundation

## Completed

The repository is prepared for a public release, without changing app code. The README is rewritten, and the architecture page has diagrams of each main flow. New: a [build guide](../../development.md), [screenshots](../../screenshots.md) from both running apps, [third-party notices](../../third-party.md), a changelog, draft [release notes](../../releases/0.1.0.md), and the contribution, security, issue, and pull request files. The owner chose the Apache License 2.0 on 2026-12-29, and `LICENSE` and `NOTICE` are added. Statements in the reference pages that did not match the code were corrected. The earlier work follows.

The bugs reproduced in the audit are fixed, and the UI is rebuilt natively on Android and iOS. Products now have size and color options, which carry through the cart, checkout, and orders. That work is merged.

The cart and checkout now check stock. The cart marks a line that is sold out or above the stock left and keeps checkout off. Placing an order checks again, and refuses the order without changing the cart when stock is short or cannot be read.

Going back from checkout to the cart now keeps the address and delivery choice. Both platforms lost them before.

Products, photos, categories, search, and stock now come from the public demo store mock.shop. An order is checked with its cart and then saved on the device. Sign-in is still the fixture.

Fixed and retested in the running apps:

- Android crash when placing an order, and on a cold order link
- Links ignored while the app is open, on both platforms. Cart and order links on iOS. `kmpcommerce://cart`, which opened Home
- Scrambled text in fields. A field now owns its text while it has focus
- Android content under the status bar
- iOS cart controls firing together, and iOS checkout dying after a tab change
- Checkout left on the Cart stack after an order
- Delivery address not saved with the order
- iOS text saved without its last letters after very fast input, in every form and in search. The fields sent edits from `onChange`, which SwiftUI can skip within one frame, and took back older store values when they lost focus

Fixed, covered by compilation and unit tests only where noted:

- Cart and wishlist writes run in one transaction. Quantity rules are unit-tested. Concurrent writes are not
- Login keeps a saved profile name for the same email. Not retested by hand

Found and fixed during this work: the iOS refresh action kept the old tab shell alive after each logout, and that shell took the next link.

## Changed

- Store API: `GraphQlClient` in `:core:network`, `ShopCatalogApi`, and `ShopOrderApi`. The fixture stays behind `storeFixture` in `CommerceBootstrap`. See [store API](../../reference/store-api.md)
- Photos: Coil on Android ([ADR 0017](../../decisions/0017-coil.md)), a small loader on iOS. Android now has the internet permission
- Cart: an item in a new currency replaces lines in the old one. Before, a US dollar line saved from the fixture made the app crash when a store item was added
- Android Release builds use R8 and resource shrinking, set in the `commerce.android.application` build plugin
- `Money` accepts CAD. A pull to refresh also loads missing categories
- Checkout form: `CheckoutRepository` remembers the draft in memory. A placed order and the end of the session forget it
- Stock: `StockSource` in `:core:model`, implemented in `:feature:catalog:data` and connected in `:bootstrap`. `CheckoutResult.StockChanged` reports a refused order
- Catalog fixture: 13 products in five categories. Products that differed only by color are now one product with a color option, so the old ids `sku-2`, `sku-14` to `sku-20`, and `sku-22` to `sku-24` no longer exist
- Variants: `VariantId`, `ProductOption`, and `ProductVariant`. Price, image, sale price, and stock belong to the variant. Cart and order lines are keyed by variant
- Page size is 8 instead of 20, so the smaller catalog still loads in pages
- Database schema version 3, with migrations `1.sqm` and `2.sqm`
- `CommerceBootstrap`: `openLink` and `pendingRoutes` replace `parse`, `guardRoute`, and `rememberPending`
- Tokens: `accentContainer`, `onAccentContainer`, `Radii.xl`
- Android: component library, string resources, one `NavHost` with a graph per tab, launcher icon, day and night window themes
- iOS: `StoreModel`, component library, String Catalog, asset catalog, one folder per feature. The Xcode project now uses a synchronized folder, so new files need no project edit
- `tools/generate_artwork.py` writes the product images and icons
- Reference docs, README, and `testing.md`

No Gradle module was added. Coil is the only new library.

## Git status

[Pull request 1](https://github.com/imranishaq87/kmp-native-commerce/pull/1) is merged into `main` as `512761d`. [Pull request 2](https://github.com/imranishaq87/kmp-native-commerce/pull/2) is merged as `847e251`. [Pull request 3](https://github.com/imranishaq87/kmp-native-commerce/pull/3) is merged as `a01ed79`. [Pull request 4](https://github.com/imranishaq87/kmp-native-commerce/pull/4) and [pull request 5](https://github.com/imranishaq87/kmp-native-commerce/pull/5), with R8, are merged. The public release work is merged through [pull request 6](https://github.com/imranishaq87/kmp-native-commerce/pull/6), and `main` is at `b5ebe71`. The iOS text fix is on the branch `fix/ios-shortened-text`, in its own pull request.

## Tests and builds

| Command | Result |
|---|---|
| `./gradlew allTests testAndroidHostTest :androidApp:assembleDebug` | BUILD SUCCESSFUL. 87 tests on the JVM and 92 on the iOS simulator, 0 failures |
| `xcodebuild` with the CI arguments | Succeeded |
| `./gradlew :androidApp:assembleRelease` | BUILD SUCCESSFUL. 2.1 MB with R8, 12.3 MB without. Unsigned |
| `xcodebuild -configuration Release`, simulator and iPhone | Succeeded. The iPhone build was not signed or run |

The iOS text fix was tested on 2026-12-29 on the iPhone 17 simulator, with a temporary test that typed one letter every 0 to 20 ms and then changed the field. That test is not in the repository. Before the fix 56 of 180 entries were saved wrong, and 7 of 15 searches. After it, none of 156 entries and none of 15 searches were. The same kind of test on the Android emulator found no wrong entry in 140, so Android is unchanged. The Gradle command and `xcodebuild` were run again after the fix, with the results above.

On 2026-12-29 the offline fixture was run on iOS with a product link opened while signed out. The link opened after sign-in.

The results above were repeated on 2026-12-29 in a fresh clone of `3c952b8`, except the Release builds for iOS. All links, image paths, and diagrams in the docs were checked then as well.

Manual checks on the iPhone 17 iOS 26.5 simulator and an Android API 36.1 emulator: sign in, search, wishlist, cart, checkout, order, order link, cart link, product link (warm, cold, and held through login), logout, and dark mode. Android also: category filter, scrolling to the last page, field errors, 1.6 text scale, and rotation during checkout. The migration ran on an iOS install that held a version 1 cart, and the cart survived.

Variants on both platforms: choosing each option, a sold-out combination, two variants of one product as separate cart lines, checkout, and the order. A link to a variant selects it on iOS, and reopening a cart line selects its variant on Android. Installs with schema 2 data upgraded and kept their cart on both platforms.

Stock on both platforms: a line above stock, checkout blocked until it is reduced, an order refused because the cart changed while checkout was open, and a valid order after that. A sold-out line was checked on iOS. A failed stock read is covered by tests only.

Checkout form on both platforms: the address and express delivery are still there after going back to the cart, and gone after logging out and in. Empty after a placed order was checked by hand on Android.

Store API on Android: home, all pages, a category, search inside a category, a sold-down item (3 left), an order refused without a connection and then placed, an unknown product link, and a start without a connection. On iOS: home, search, a product, and an order. On both: adding a store item to a cart that held an old US dollar line.

iOS without a connection, simulated by failing every request with the system's "not connected" error: a start with saved products and photos, a start with nothing saved, an unsaved product, an order refused and then placed, and "Try again" after the connection returned. On both platforms, photos that failed to load stayed blank after the connection returned. They now try again while on screen, and came back without a tap.

Release builds on the same simulator and emulator: sign in, a product link, an order, a restart that kept the login, search, a start without a connection, and logout. Android was a new install, signed with the debug key outside the repository.

Android Release with R8, also: an update over the build without R8 that kept the login and cart, rotation during checkout, an order refused without a connection and then placed, an unknown product link, a restore after the system stopped the app, a category, the wishlist, and orders. Creating an account was not checked.

Not run: SwiftLint, Detekt, Ktlint, coverage, UI tests (none exist), a physical device, iPad or tablet layouts, iOS 16, TalkBack or VoiceOver, right-to-left layout, the migration from schema 1 on Android.

GitHub Actions ran once on the pull request. The Android job passed. The iOS job never started, because GitHub had no free macOS runner. CI is now disabled by the owner's choice.

## Known issues

- The iOS token store ignores a failed Keychain write. An unsigned simulator build signs in, but the login is gone after a restart.
- `guard()` in `:core:navigation` has no caller. The shells switch on the session state.
- Android's default backup is not turned off, so placed orders with their address can be part of a device backup.
- The wishlist saves the product, not the chosen variant.
- The demo store belongs to Shopify and can change or stop. `storeFixture` switches to offline data.
- A cart line or wishlist item saved from the old fixture cannot be opened. The cart shows the line as out of stock, and adding an item in Canadian dollars removes it.
- A real Shopify store has not been tried.
- Demo store stock is fixed and is not reserved. A real server must check again when it places the order.
- The product screen does not limit how many are added. The cart marks the line instead.
- `SessionController.expire()` has no caller, so an expired session is not handled while the app is open.
- Several store command handlers still let a thrown exception abort the iOS process.
- Repositories, migrations, and the wishlist, orders, and profile stores have no automated tests.
- Logout keeps the local cart and wishlist for the same shopper.
- The mock fixture always issues `user-1`. Isolation uses the stored profile email.
- HTTPS App Links are not registered. The app registers `kmpcommerce://`.
- A standalone iOS unit-test executable cannot open the Keychain (`errSecNotAvailable`).

## Remaining

Before the repository becomes public, the owner decides on the author email that the commit history shows, and on the visibility change itself. After that, private vulnerability reporting should be switched on, because `SECURITY.md` points to it.

The known issues above, in the order the owner chooses. Physical devices and a real Shopify store have not been tried. A store release still needs signing on both platforms.

## Next starting point

For the release, review `README.md`, then the owner decisions above. For the code, open `feature/catalog/data/src/commonMain/kotlin/dev/imranishaq/commerce/feature/catalog/data/ShopCatalogApi.kt`, then read `ShopCatalogMapper.kt` beside it and `OrderApi.kt` in `:feature:checkout:data`.
