package dev.imranishaq.commerce.core.navigation

import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.model.ProductId

sealed interface AppRoute {
    data object Login : AppRoute
    data object Signup : AppRoute
    data object CatalogHome : AppRoute
    data class Product(val id: ProductId) : AppRoute
    data object Wishlist : AppRoute
    data object Cart : AppRoute
    data object Checkout : AppRoute
    data object Profile : AppRoute
    data object Orders : AppRoute
    data class OrderDetails(val id: OrderId) : AppRoute
    data object Settings : AppRoute
    data object Unrecognized : AppRoute
}

enum class AppTab {
    Home,
    Wishlist,
    Cart,
    Profile,
}

fun AppRoute.tab(): AppTab? = when (this) {
    AppRoute.CatalogHome, is AppRoute.Product -> AppTab.Home
    AppRoute.Wishlist -> AppTab.Wishlist
    AppRoute.Cart, AppRoute.Checkout -> AppTab.Cart
    AppRoute.Profile, AppRoute.Orders, is AppRoute.OrderDetails, AppRoute.Settings -> AppTab.Profile
    AppRoute.Login, AppRoute.Signup, AppRoute.Unrecognized -> null
}

fun AppRoute.isPublic(): Boolean = this == AppRoute.Login || this == AppRoute.Signup
