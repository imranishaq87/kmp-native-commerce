package dev.imranishaq.commerce.android.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.imranishaq.commerce.android.designsystem.CommerceTheme
import dev.imranishaq.commerce.android.feature.auth.LoginRoute
import dev.imranishaq.commerce.android.feature.auth.SignupRoute
import dev.imranishaq.commerce.android.feature.cart.CartRoute
import dev.imranishaq.commerce.android.feature.catalog.CatalogRoute
import dev.imranishaq.commerce.android.feature.catalog.ProductRoute
import dev.imranishaq.commerce.android.feature.checkout.CheckoutRoute
import dev.imranishaq.commerce.android.feature.orders.OrderDetailsRoute
import dev.imranishaq.commerce.android.feature.orders.OrdersRoute
import dev.imranishaq.commerce.android.feature.profile.ProfileRoute
import dev.imranishaq.commerce.android.feature.wishlist.WishlistRoute
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.navigation.AppRoute
import dev.imranishaq.commerce.core.navigation.AppTab
import dev.imranishaq.commerce.core.navigation.GuardDecision
import dev.imranishaq.commerce.core.security.SessionState
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot
import dev.imranishaq.commerce.feature.cart.presenter.CartIntent
import dev.imranishaq.commerce.feature.wishlist.model.WishlistSnapshot
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistIntent

@Composable
fun CommerceApp(deepLink: String? = null) {
    CommerceTheme {
        val session by CommerceBootstrap.session().collectAsStateWithLifecycle()
        var showSignup by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(deepLink, session) {
            val raw = deepLink ?: return@LaunchedEffect
            when (val decision = CommerceBootstrap.guardRoute(CommerceBootstrap.parse(raw))) {
                is GuardDecision.RedirectToLogin -> CommerceBootstrap.rememberPending(decision.pending)
                is GuardDecision.Open -> if (session is SessionState.Authenticated) {
                    CommerceBootstrap.rememberPending(decision.route)
                }
            }
        }
        when {
            session is SessionState.Restoring -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            session !is SessionState.Authenticated -> {
                if (showSignup) {
                    SignupRoute(onSignedIn = { showSignup = false }, onLogin = { showSignup = false })
                } else {
                    LoginRoute(onSignedIn = {}, onSignup = { showSignup = true })
                }
            }
            else -> TabShell()
        }
    }
}

@Composable
private fun TabShell() {
    var tab by rememberSaveable { mutableStateOf(AppTab.Home) }
    val homeNav = rememberNavController()
    val wishNav = rememberNavController()
    val cartNav = rememberNavController()
    val profileNav = rememberNavController()
    val cartStore = remember { CommerceBootstrap.cartStore() }
    val wishlistStore = remember { CommerceBootstrap.wishlistStore() }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            cartStore.close()
            wishlistStore.close()
        }
    }
    LaunchedEffect(Unit) {
        when (val pending = CommerceBootstrap.consumePending()) {
            is AppRoute.Product -> {
                tab = AppTab.Home
                homeNav.navigate("product/${pending.id.value}")
            }
            is AppRoute.OrderDetails -> {
                tab = AppTab.Profile
                profileNav.navigate("order/${pending.id.value}")
            }
            AppRoute.Cart -> tab = AppTab.Cart
            else -> Unit
        }
    }
    Scaffold(
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Text(item.name.take(1)) },
                        label = { Text(item.name) },
                    )
                }
            }
        },
    ) { padding ->
        when (tab) {
            AppTab.Home -> TabHost(homeNav, Modifier.padding(padding), "home") {
                composable("home") { CatalogRoute(onProduct = { homeNav.navigate("product/${it.value}") }) }
                composable("product/{id}") { entry ->
                    ProductRoute(
                        productId = entry.arguments?.getString("id").orEmpty(),
                        onAddToCart = { product ->
                            cartStore.dispatch(CartIntent.Add(CartProductSnapshot(product.id, product.title, product.price)))
                        },
                        onToggleWishlist = { product ->
                            wishlistStore.dispatch(
                                WishlistIntent.Toggle(WishlistSnapshot(product.id, product.title, product.price)),
                            )
                        },
                    )
                }
            }
            AppTab.Wishlist -> TabHost(wishNav, Modifier.padding(padding), "wishlist") {
                composable("wishlist") {
                    WishlistRoute(onProduct = {
                        tab = AppTab.Home
                        homeNav.navigate("product/${it.value}")
                    })
                }
            }
            AppTab.Cart -> TabHost(cartNav, Modifier.padding(padding), "cart") {
                composable("cart") { CartRoute(onCheckout = { cartNav.navigate("checkout") }) }
                composable("checkout") {
                    CheckoutRoute(onPlaced = { order ->
                        tab = AppTab.Profile
                        profileNav.navigate("order/${order.value}")
                    })
                }
            }
            AppTab.Profile -> TabHost(profileNav, Modifier.padding(padding), "profile") {
                composable("profile") {
                    ProfileRoute(
                        onOrders = { profileNav.navigate("orders") },
                        onLoggedOut = {},
                    )
                }
                composable("orders") { OrdersRoute(onOrder = { profileNav.navigate("order/${it.value}") }) }
                composable("order/{id}") { entry -> OrderDetailsRoute(entry.arguments?.getString("id").orEmpty()) }
            }
        }
    }
}

@Composable
private fun TabHost(
    nav: NavHostController,
    modifier: Modifier,
    start: String,
    builder: androidx.navigation.NavGraphBuilder.() -> Unit,
) {
    NavHost(navController = nav, startDestination = start, modifier = modifier, builder = builder)
}
