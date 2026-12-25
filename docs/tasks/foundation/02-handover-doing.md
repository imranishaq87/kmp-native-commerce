# 02. Session handover

**Date:** 2026-12-25
**Status:** doing
**Parent:** foundation

## Completed

The bugs reproduced in the audit are fixed, and the UI is rebuilt natively on Android and iOS. Products now have size and color options, which carry through the cart, checkout, and orders. That work is merged.

The cart and checkout now check stock. The cart marks a line that is sold out or above the stock left and keeps checkout off. Placing an order checks again, and refuses the order without changing the cart when stock is short or cannot be read.

Going back from checkout to the cart now keeps the address and delivery choice. Both platforms lost them before.

Fixed and retested in the running apps:

- Android crash when placing an order, and on a cold order link
- Links ignored while the app is open, on both platforms. Cart and order links on iOS. `kmpcommerce://cart`, which opened Home
- Scrambled text in fields. A field now owns its text while it has focus
- Android content under the status bar
- iOS cart controls firing together, and iOS checkout dying after a tab change
- Checkout left on the Cart stack after an order
- Delivery address not saved with the order

Fixed, covered by compilation and unit tests only where noted:

- Cart and wishlist writes run in one transaction. Quantity rules are unit-tested. Concurrent writes are not
- Login keeps a saved profile name for the same email. Not retested by hand

Found and fixed during this work: the iOS refresh action kept the old tab shell alive after each logout, and that shell took the next link.

## Changed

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

No Gradle module and no third-party library was added.

## Git status

[Pull request 1](https://github.com/imranishaq87/kmp-native-commerce/pull/1) is merged into `main` as `512761d`. The stock check is on the branch `feature/stock-check`, pushed and open as a pull request into `main`.

## Tests and builds

| Command | Result |
|---|---|
| `./gradlew allTests testAndroidHostTest :androidApp:assembleDebug` | BUILD SUCCESSFUL. 75 tests on the JVM and 79 on the iOS simulator, 0 failures |
| `xcodebuild` with the CI arguments | Succeeded |

Manual checks on the iPhone 17 iOS 26.5 simulator and an Android API 36.1 emulator: sign in, search, wishlist, cart, checkout, order, order link, cart link, product link (warm, cold, and held through login), logout, and dark mode. Android also: category filter, scrolling to the last page, field errors, 1.6 text scale, and rotation during checkout. The migration ran on an iOS install that held a version 1 cart, and the cart survived.

Variants on both platforms: choosing each option, a sold-out combination, two variants of one product as separate cart lines, checkout, and the order. A link to a variant selects it on iOS, and reopening a cart line selects its variant on Android. Installs with schema 2 data upgraded and kept their cart on both platforms.

Stock on both platforms: a line above stock, checkout blocked until it is reduced, an order refused because the cart changed while checkout was open, and a valid order after that. A sold-out line was checked on iOS. A failed stock read is covered by tests only.

Checkout form on both platforms: the address and express delivery are still there after going back to the cart, and gone after logging out and in. Empty after a placed order was checked by hand on Android.

Not run: SwiftLint, Detekt, Ktlint, coverage, UI tests (none exist), a Release build, a physical device, iPad or tablet layouts, iOS 16, TalkBack or VoiceOver, right-to-left layout, the migration from schema 1 on Android.

GitHub Actions ran once on the pull request. The Android job passed. The iOS job never started, because GitHub had no free macOS runner. CI is now disabled by the owner's choice.

## Known issues

- A cart line saved before variants has no option label. If its product was merged, tapping the line shows "We couldn't find that item". It can still be bought or removed.
- The wishlist saves the product, not the chosen variant.
- Fixture stock is fixed and is not reserved. A real server must check again when it places the order.
- The product screen does not limit how many are added. The cart marks the line instead.
- Product images are bundled. Remote images need an image-library ADR.
- `SessionController.expire()` has no caller, and `HttpClientHolder` is not used by any feature.
- Several store command handlers still let a thrown exception abort the iOS process.
- Repositories, migrations, and the wishlist, orders, and profile stores have no automated tests.
- Logout keeps the local cart and wishlist for the same shopper.
- The mock fixture always issues `user-1`. Isolation uses the stored profile email.
- HTTPS App Links are not registered. The app registers `kmpcommerce://`.
- A standalone iOS unit-test executable cannot open the Keychain (`errSecNotAvailable`).

## Remaining

Owner review and merge of the stock check. After that, the known issues above in the order the owner chooses.

## Next starting point

Open `core/model/src/commonMain/kotlin/dev/imranishaq/commerce/core/model/Stock.kt`, then review `cartReducer` in `CartStore.kt` and `placeOrder` in `CheckoutData.kt`, which use it.
