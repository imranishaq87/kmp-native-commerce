package dev.imranishaq.commerce.android.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import dev.imranishaq.commerce.android.feature.cart.CartRoute
import dev.imranishaq.commerce.android.feature.catalog.CatalogRoute
import dev.imranishaq.commerce.android.feature.catalog.ProductActions
import dev.imranishaq.commerce.android.feature.catalog.ProductRoute
import dev.imranishaq.commerce.android.feature.checkout.CheckoutRoute
import dev.imranishaq.commerce.android.feature.orders.OrderDetailsRoute
import dev.imranishaq.commerce.android.feature.orders.OrdersRoute
import dev.imranishaq.commerce.android.feature.profile.ProfileRoute
import dev.imranishaq.commerce.android.feature.wishlist.WishlistRoute
import dev.imranishaq.commerce.core.navigation.AppTab
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot
import dev.imranishaq.commerce.feature.cart.presenter.CartIntent
import dev.imranishaq.commerce.feature.cart.presenter.CartStore
import dev.imranishaq.commerce.feature.catalog.model.Product
import dev.imranishaq.commerce.feature.catalog.model.ProductVariant
import dev.imranishaq.commerce.feature.wishlist.model.WishlistSnapshot
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistIntent
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistStore

internal class ShopStores(val cart: CartStore, val wishlist: WishlistStore)

@Composable
internal fun ShopNavHost(
    controller: NavHostController,
    navigator: ShopNavigator,
    stores: ShopStores,
    modifier: Modifier,
) {
    NavHost(controller, startDestination = AppTab.Home.graph, modifier = modifier) {
        tab(AppTab.Home) {
            composable(AppTab.Home.route(Routes.ROOT)) {
                val saved by stores.wishlist.state.collectAsStateWithLifecycle()
                CatalogRoute(
                    savedIds = saved.items.mapTo(mutableSetOf()) { it.id },
                    onProduct = { navigator.openProduct(AppTab.Home, it) },
                    onToggleSaved = {
                        stores.wishlist.toggle(WishlistSnapshot(it.id, it.title, it.price, it.imageKey))
                    },
                )
            }
            product(AppTab.Home, navigator, stores)
        }
        tab(AppTab.Wishlist) {
            composable(AppTab.Wishlist.route(Routes.ROOT)) {
                WishlistRoute(
                    onProduct = { navigator.openProduct(AppTab.Wishlist, it) },
                    onBrowse = { navigator.select(AppTab.Home) },
                )
            }
            product(AppTab.Wishlist, navigator, stores)
        }
        cart(navigator, stores)
        profile(navigator)
    }
}

private fun NavGraphBuilder.cart(navigator: ShopNavigator, stores: ShopStores) = tab(AppTab.Cart) {
    composable(AppTab.Cart.route(Routes.ROOT)) {
        CartRoute(
            onCheckout = navigator::openCheckout,
            onProduct = { navigator.openVariant(AppTab.Cart, it) },
            onBrowse = { navigator.select(AppTab.Home) },
        )
    }
    product(AppTab.Cart, navigator, stores)
    composable(AppTab.Cart.route(Routes.CHECKOUT)) {
        CheckoutRoute(onBack = navigator::back, onPlaced = navigator::showPlacedOrder)
    }
}

private fun NavGraphBuilder.profile(navigator: ShopNavigator) = tab(AppTab.Profile) {
    composable(AppTab.Profile.route(Routes.ROOT)) {
        ProfileRoute(onOrders = navigator::openOrders, onWishlist = { navigator.select(AppTab.Wishlist) })
    }
    composable(AppTab.Profile.route(Routes.ORDERS)) {
        OrdersRoute(onBack = navigator::back, onOrder = navigator::openListedOrder)
    }
    composable(AppTab.Profile.route(Routes.ORDER)) { entry ->
        OrderDetailsRoute(entry.arguments?.getString("id").orEmpty(), onBack = navigator::back)
    }
}

private fun NavGraphBuilder.product(tab: AppTab, navigator: ShopNavigator, stores: ShopStores) {
    composable(tab.route(Routes.PRODUCT)) { entry ->
        val id = entry.arguments?.getString("id").orEmpty()
        val cart by stores.cart.state.collectAsStateWithLifecycle()
        val wishlist by stores.wishlist.state.collectAsStateWithLifecycle()
        ProductRoute(
            productId = id,
            isSaved = wishlist::contains,
            inCart = { variant -> cart.lines.firstOrNull { it.variantId == variant }?.quantity ?: 0 },
            actions = ProductActions(
                onBack = navigator::back,
                onViewCart = navigator::showCart,
                onAddToCart = { product, variant ->
                    stores.cart.dispatch(CartIntent.Add(product.toCartSnapshot(variant)))
                },
                onToggleSaved = {
                    stores.wishlist.toggle(WishlistSnapshot(it.id, it.title, it.price, it.details.imageKey))
                },
            ),
        )
    }
}

private fun NavGraphBuilder.tab(tab: AppTab, content: NavGraphBuilder.() -> Unit) =
    navigation(startDestination = tab.route(Routes.ROOT), route = tab.graph, builder = content)

private fun WishlistStore.toggle(snapshot: WishlistSnapshot) = dispatch(WishlistIntent.Toggle(snapshot))

private fun Product.toCartSnapshot(variant: ProductVariant) =
    CartProductSnapshot(id, variant.id, title, variant.label, variant.price, variant.imageKey)
