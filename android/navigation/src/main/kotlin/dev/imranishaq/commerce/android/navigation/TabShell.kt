package dev.imranishaq.commerce.android.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.imranishaq.commerce.android.designsystem.CommerceIcon
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.android.designsystem.R as DsR
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.navigation.AppTab
import dev.imranishaq.commerce.feature.cart.presenter.CartIntent
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistIntent

/** Screens that own the bottom edge with their purchase action. */
private val screensWithoutTabs = setOf(Routes.PRODUCT, Routes.CHECKOUT)

@Composable
internal fun TabShell() {
    val controller = rememberNavController()
    val navigator = remember(controller) { ShopNavigator(controller) }
    val cart = remember { CommerceBootstrap.cartStore() }
    val wishlist = remember { CommerceBootstrap.wishlistStore() }
    DisposableEffect(cart, wishlist) {
        cart.dispatch(CartIntent.Appear)
        wishlist.dispatch(WishlistIntent.Appear)
        onDispose {
            cart.close()
            wishlist.close()
        }
    }
    val cartState by cart.state.collectAsStateWithLifecycle()
    val destination = controller.currentBackStackEntryAsState().value?.destination
    Scaffold(
        bottomBar = {
            if (destination?.route?.substringAfter('/') !in screensWithoutTabs) {
                TabBar(destination, cartState.itemCount, navigator::select)
            }
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        ShopNavHost(
            controller,
            navigator,
            ShopStores(cart, wishlist),
            Modifier.padding(padding).consumeWindowInsets(padding),
        )
    }
    // NavHost sets its graph during composition, so routes opened from an effect are always valid.
    LaunchedEffect(navigator) {
        CommerceBootstrap.pendingRoutes().collect { route ->
            CommerceBootstrap.consumePending()
            navigator.open(route)
        }
    }
}

@Composable
private fun TabBar(destination: NavDestination?, cartCount: Int, onSelect: (AppTab) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        AppTab.entries.forEach { tab ->
            val selected = destination?.hierarchy?.any { it.route == tab.graph } == true
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    BadgedBox(badge = { if (tab == AppTab.Cart && cartCount > 0) Badge { Text("$cartCount") } }) {
                        CommerceIcon(tab.icon)
                    }
                },
                label = { Text(stringResource(tab.label), style = CommerceType.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            )
        }
    }
}

private val AppTab.icon: Int
    get() = when (this) {
        AppTab.Home -> DsR.drawable.ic_home
        AppTab.Wishlist -> DsR.drawable.ic_heart
        AppTab.Cart -> DsR.drawable.ic_bag
        AppTab.Profile -> DsR.drawable.ic_person
    }

private val AppTab.label: Int
    get() = when (this) {
        AppTab.Home -> R.string.tab_home
        AppTab.Wishlist -> R.string.tab_wishlist
        AppTab.Cart -> R.string.tab_cart
        AppTab.Profile -> R.string.tab_profile
    }
