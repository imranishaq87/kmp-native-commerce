package dev.imranishaq.commerce.bootstrap

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.database.DriverFactory
import dev.imranishaq.commerce.core.database.createDatabase
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.navigation.AppRoute
import dev.imranishaq.commerce.core.navigation.PendingRoute
import dev.imranishaq.commerce.core.navigation.parseDeepLink
import dev.imranishaq.commerce.core.network.GraphQlClient
import dev.imranishaq.commerce.core.network.HttpClientHolder
import dev.imranishaq.commerce.core.network.MockScenario
import dev.imranishaq.commerce.core.security.EpochClock
import dev.imranishaq.commerce.core.security.SecureTokenStore
import dev.imranishaq.commerce.core.security.SessionController
import dev.imranishaq.commerce.core.security.SessionState
import dev.imranishaq.commerce.feature.auth.domain.LoginUseCase
import dev.imranishaq.commerce.feature.auth.domain.LogoutUseCase
import dev.imranishaq.commerce.feature.auth.domain.RestoreSessionUseCase
import dev.imranishaq.commerce.feature.auth.domain.SignupUseCase
import dev.imranishaq.commerce.feature.auth.presenter.LoginStore
import dev.imranishaq.commerce.feature.auth.presenter.SignupStore
import dev.imranishaq.commerce.feature.cart.domain.AddToCartUseCase
import dev.imranishaq.commerce.feature.cart.domain.ChangeCartQuantityUseCase
import dev.imranishaq.commerce.feature.cart.domain.CheckStockUseCase
import dev.imranishaq.commerce.feature.cart.domain.ObserveCartUseCase
import dev.imranishaq.commerce.feature.cart.presenter.CartStore
import dev.imranishaq.commerce.feature.catalog.domain.LoadCatalogPageUseCase
import dev.imranishaq.commerce.feature.catalog.domain.LoadCategoriesUseCase
import dev.imranishaq.commerce.feature.catalog.domain.LoadProductUseCase
import dev.imranishaq.commerce.feature.catalog.presenter.CatalogStore
import dev.imranishaq.commerce.feature.catalog.presenter.ProductDetailsStore
import dev.imranishaq.commerce.feature.checkout.domain.CheckCheckoutStockUseCase
import dev.imranishaq.commerce.feature.checkout.domain.CheckoutDraftUseCase
import dev.imranishaq.commerce.feature.checkout.domain.LoadCheckoutSummaryUseCase
import dev.imranishaq.commerce.feature.checkout.domain.PlaceOrderUseCase
import dev.imranishaq.commerce.feature.checkout.presenter.CheckoutStore
import dev.imranishaq.commerce.feature.orders.domain.LoadOrderUseCase
import dev.imranishaq.commerce.feature.orders.domain.LoadOrdersUseCase
import dev.imranishaq.commerce.feature.orders.presenter.OrderDetailsStore
import dev.imranishaq.commerce.feature.orders.presenter.OrdersStore
import dev.imranishaq.commerce.feature.profile.domain.LoadProfileUseCase
import dev.imranishaq.commerce.feature.profile.domain.LogoutProfileUseCase
import dev.imranishaq.commerce.feature.profile.domain.UpdateProfileNameUseCase
import dev.imranishaq.commerce.feature.profile.presenter.ProfileStore
import dev.imranishaq.commerce.feature.wishlist.domain.ObserveWishlistUseCase
import dev.imranishaq.commerce.feature.wishlist.domain.ToggleWishlistUseCase
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** A public demo store that needs no key. See docs/reference/store-api.md to use a real one. */
private const val STORE_API_URL = "https://mock.shop/api"

/** Set a scenario, such as `MockScenario.Success`, to run on bundled data without a network. */
private val storeFixture: MockScenario? = null

expect class BootstrapConfig

object CommerceBootstrap {
    private var started = false
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val pending = PendingRoute()

    fun start(config: BootstrapConfig) {
        if (started) return
        startKoin { modules(bootstrapModule(config)) }
        started = true
        scope.launch {
            try {
                koin().get<RestoreSessionUseCase>().invoke()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // The shell must leave Restoring even if restore fails after the token read.
            }
            koin().get<SessionController>().finishRestore()
        }
        // The form holds an address, so it must not outlive the shopper's session.
        scope.launch {
            session().collect { if (it !is SessionState.Authenticated) koin().get<CheckoutDraftUseCase>().forget() }
        }
    }

    fun session(): StateFlow<SessionState> = koin().get<SessionController>().state

    /**
     * Keeps a deep link until the signed-in shell opens it. The shell exists only for an
     * authenticated session, so a link received earlier waits for login.
     */
    fun openLink(link: String) {
        val route = parseDeepLink(link)
        if (route != AppRoute.Unrecognized) pending.remember(route)
    }

    fun pendingRoutes(): Flow<AppRoute> = pending.routes

    fun consumePending(): AppRoute? = pending.consume()

    fun loginStore(): LoginStore = LoginStore(koin().get())
    fun signupStore(): SignupStore = SignupStore(koin().get())
    fun catalogStore(): CatalogStore = CatalogStore(koin().get(), koin().get())
    fun productStore(id: String): ProductDetailsStore = ProductDetailsStore(ProductId(id), koin().get())
    fun cartStore(): CartStore = CartStore(koin().get(), koin().get(), koin().get(), koin().get())
    fun wishlistStore(): WishlistStore = WishlistStore(koin().get(), koin().get())
    fun checkoutStore(): CheckoutStore = CheckoutStore(koin().get(), koin().get(), koin().get(), koin().get())
    fun ordersStore(): OrdersStore = OrdersStore(koin().get())
    fun orderStore(id: String): OrderDetailsStore = OrderDetailsStore(OrderId(id), koin().get())
    fun profileStore(): ProfileStore = ProfileStore(koin().get(), koin().get(), koin().get())

    fun close() {
        if (!started) return
        KoinPlatform.getKoin().get<HttpClientHolder>().close()
        stopKoin()
        started = false
    }
}

internal expect fun platformDriverFactory(config: BootstrapConfig): DriverFactory

internal expect fun platformTokenStore(config: BootstrapConfig): SecureTokenStore

@OptIn(ExperimentalTime::class)
private fun bootstrapModule(config: BootstrapConfig) = module {
    single { HttpClientHolder() }
    single { GraphQlClient(get<HttpClientHolder>().jsonPost(STORE_API_URL)) }
    single<CommerceDatabase> { createDatabase(platformDriverFactory(config)) }
    single<SecureTokenStore> { platformTokenStore(config) }
    single<EpochClock> { EpochClock { Clock.System.now().epochSeconds } }
    single { SessionController(get(), get<EpochClock>()::nowEpochSeconds) }
    includes(
        dev.imranishaq.commerce.feature.auth.data.authDataModule(),
        dev.imranishaq.commerce.feature.catalog.data.catalogDataModule(storeFixture),
        dev.imranishaq.commerce.feature.cart.data.cartDataModule(),
        dev.imranishaq.commerce.feature.wishlist.data.wishlistDataModule(),
        dev.imranishaq.commerce.feature.checkout.data.checkoutDataModule(storeFixture),
        dev.imranishaq.commerce.feature.orders.data.ordersDataModule(),
        dev.imranishaq.commerce.feature.profile.data.profileDataModule(),
    )
    factory { LoginUseCase(get()) }
    factory { SignupUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { RestoreSessionUseCase(get()) }
    factory { LoadCatalogPageUseCase(get()) }
    factory { LoadProductUseCase(get()) }
    factory { LoadCategoriesUseCase(get()) }
    factory { ObserveCartUseCase(get()) }
    factory { CheckStockUseCase(get()) }
    factory { AddToCartUseCase(get()) }
    factory { ChangeCartQuantityUseCase(get()) }
    factory { ObserveWishlistUseCase(get()) }
    factory { ToggleWishlistUseCase(get()) }
    factory { LoadCheckoutSummaryUseCase(get()) }
    factory { CheckCheckoutStockUseCase(get()) }
    factory { CheckoutDraftUseCase(get()) }
    factory { PlaceOrderUseCase(get()) }
    factory { LoadOrdersUseCase(get()) }
    factory { LoadOrderUseCase(get()) }
    factory { LoadProfileUseCase(get()) }
    factory { UpdateProfileNameUseCase(get()) }
    factory { LogoutProfileUseCase { get<LogoutUseCase>().invoke() } }
}

private fun koin() = KoinPlatform.getKoin()
