# User guide

KMP Native Commerce is a sample commerce app by Muhammad Imran Ishaq. It runs on Android and iPhone. Kotlin holds the shared rules. Each platform draws its own screens.

Products come from an online demo store. Sign-in and payment are fixtures inside the app, so no real person is authenticated and no payment is taken.

## Sign in

Open the app. While the saved session is restored, a loading indicator is shown.

Create an account or log in with any valid email and a password of at least 8 characters. After a successful login the four tabs appear: Home, Wishlist, Cart, and Profile.

Log out from Profile. The token is cleared and the signed-in screens close. The cart and wishlist stay on the device for the same email. A later login with a different email clears the cart, wishlist, and local orders.

## Shop

Home lists the products of the online demo store, with a featured product and the store's categories. The first page is kept on the device and shown when there is no connection. More products load as you scroll, and pulling down refreshes. Search and the category chips narrow the list. The heart on a product saves it to the wishlist. Open a product to see its photos, price, sizes, colors, and stock, then add it to the cart.

The Cart tab shows how many items are waiting. Cart lines can change quantity, and the bin at a quantity of one removes the line. A line that is sold out or above the stock left is marked, and checkout stays off until it is changed or removed. Stock is checked again before an order is placed. Checkout asks for a name, street, city, and postal code, offers standard or express delivery, and places a simulated order with the fixture card. Going back to the cart keeps the address and delivery choice until the order is placed, the shopper logs out, or the app closes. The order then opens. Orders keep their items, delivery cost, and address, and stay listed under Profile.

If the catalog refresh fails and a previous page was saved, the saved products stay on screen.

## Deep links

These links open whether the app is closed or already running. If you are signed out, the app keeps the link and opens it after login.

- `kmpcommerce://app/product/sku-1`
- `kmpcommerce://app/product/sku-11-ink-standard`, which opens the Market Tote with Ink and Standard selected
- `kmpcommerce://app/cart`
- `kmpcommerce://app/orders/{id}`

Android registers the `kmpcommerce` scheme. HTTPS links for `commerce.imranishaq.dev` are parsed, but that host is not registered as an App Link.

## Build

See the [README](../../README.md) for SDK requirements and build commands.
