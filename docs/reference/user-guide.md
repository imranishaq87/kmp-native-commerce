# User guide

KMP Native Commerce is a sample commerce app by Muhammad Imran Ishaq. It runs on Android and iPhone. Kotlin holds the shared rules. Each platform draws its own screens.

The store talks to a mock API fixture inside the app. That fixture does not authenticate a real person or take a real payment.

## Sign in

Open the app. While the saved session is restored, a loading indicator is shown.

Create an account or log in with any valid email and a password of at least 8 characters. After a successful login the four tabs appear: Home, Wishlist, Cart, and Profile.

Log out from Profile. The token is cleared and the signed-in screens close. The cart and wishlist stay on the device for the same email. A later login with a different email clears the cart, wishlist, and local orders.

## Shop

Home lists fixture products, 20 per page. Search filters by title. Open a product to read the details, add it to the cart, or toggle the wishlist.

Cart lines can change quantity. Quantity zero removes the line. Checkout asks for a delivery address of at least 8 characters and places a simulated order with the mock payment method. Orders appear under Profile.

If the catalog refresh fails and a previous page was saved, the saved products stay on screen.

## Deep links

These links open after sign-in. If you are signed out, the app keeps the link and opens it after login.

- `kmpcommerce://app/product/sku-1`
- `kmpcommerce://app/cart`
- `kmpcommerce://app/orders/{id}`

Android registers the `kmpcommerce` scheme. HTTPS links for `commerce.imranishaq.dev` are parsed, but that host is not registered as an App Link.

## Build

See the [README](../../README.md) for SDK requirements and build commands.
