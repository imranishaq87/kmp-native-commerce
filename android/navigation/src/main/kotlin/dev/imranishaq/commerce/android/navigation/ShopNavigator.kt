package dev.imranishaq.commerce.android.navigation

import android.net.Uri
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.core.navigation.AppRoute
import dev.imranishaq.commerce.core.navigation.AppTab
import dev.imranishaq.commerce.core.navigation.tab
import dev.imranishaq.commerce.feature.catalog.model.Product
import dev.imranishaq.commerce.feature.orders.model.OrderDetails

/** Route patterns. Each is prefixed with its tab's graph, so every tab keeps its own copy. */
internal object Routes {
    const val ROOT = "root"
    const val PRODUCT = "product/{id}"
    const val CHECKOUT = "checkout"
    const val ORDERS = "orders"
    const val ORDER = "order/{id}"
}

internal val AppTab.graph: String get() = name.lowercase()

internal fun AppTab.route(pattern: String): String = "$graph/$pattern"

/**
 * One controller holds a nested graph per tab. Changing tab saves the current stack and
 * restores the next one, so no tab can be navigated before its graph exists.
 */
internal class ShopNavigator(private val controller: NavHostController) {
    fun back() {
        controller.popBackStack()
    }

    /** Selecting the current tab again returns to its first screen. */
    fun select(tab: AppTab) {
        val isCurrent = controller.currentDestination?.hierarchy?.any { it.route == tab.graph } == true
        if (isCurrent) popToRoot(tab) else show(tab)
    }

    fun openProduct(tab: AppTab, id: ProductId) = push(tab, "product/${Uri.encode(id.value)}")

    /** Opens the product with this variant selected. */
    fun openVariant(tab: AppTab, id: VariantId) = openProduct(tab, ProductId(id.value))

    fun openCheckout() = push(AppTab.Cart, Routes.CHECKOUT)

    fun openOrders() = push(AppTab.Profile, Routes.ORDERS)

    /** Opens an order above the order list, so back returns to the list. */
    fun openListedOrder(id: OrderId) = push(AppTab.Profile, "order/${Uri.encode(id.value)}")

    fun showCart() {
        show(AppTab.Cart)
        popToRoot(AppTab.Cart)
    }

    /** Checkout is finished, so it leaves the cart stack before the order opens. */
    fun showPlacedOrder(id: OrderId) {
        popToRoot(AppTab.Cart)
        openOrder(id)
    }

    fun open(route: AppRoute) {
        when (route) {
            is AppRoute.Product -> {
                show(AppTab.Home)
                popToRoot(AppTab.Home)
                openProduct(AppTab.Home, route.id)
            }
            is AppRoute.OrderDetails -> openOrder(route.id)
            AppRoute.Cart -> showCart()
            else -> route.tab()?.let(::show)
        }
    }

    private fun openOrder(id: OrderId) {
        show(AppTab.Profile)
        popToRoot(AppTab.Profile)
        openListedOrder(id)
    }

    private fun show(tab: AppTab) = controller.navigate(tab.graph) {
        popUpTo(controller.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    private fun popToRoot(tab: AppTab) {
        controller.popBackStack(tab.route(Routes.ROOT), inclusive = false)
    }

    private fun push(tab: AppTab, path: String) = controller.navigate(tab.route(path)) { launchSingleTop = true }
}
