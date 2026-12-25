package dev.imranishaq.commerce.feature.checkout.data

import app.cash.sqldelight.driver.native.inMemoryDriver
import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.StockProblem
import dev.imranishaq.commerce.core.model.StockResult
import dev.imranishaq.commerce.core.model.StockSource
import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.network.MockScenario
import dev.imranishaq.commerce.core.security.EpochClock
import dev.imranishaq.commerce.feature.checkout.api.CheckoutResult
import dev.imranishaq.commerce.feature.checkout.model.CheckoutDraft
import dev.imranishaq.commerce.feature.checkout.model.DeliveryAddress
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

/** Runs on iOS because the native driver is the only SQLite driver the shared tests can open. */
class VariantOrderTest {
    private val database = CommerceDatabase(inMemoryDriver(CommerceDatabase.Schema))
    private val queries = database.commerceQueries
    private val draft =
        CheckoutDraft(DeliveryAddress("Sam Lee", "12 Main Street", "Leeds", "LS1 4AP"), "standard", "mock-card")

    init {
        queries.upsertCart("sku-11-ink-standard", "sku-11", "Tote", "Ink · Standard", 3400, "USD", 1, "tote_ink")
        queries.upsertCart("sku-11-natural-large", "sku-11", "Tote", "Natural · Large", 4200, "USD", 2, "tote_natural")
    }

    private fun repository(orders: OrderApi = FixtureOrderApi(MockScenario.Success), stock: StockSource) =
        CheckoutRepositoryImpl(database, EpochClock { 7 }, stock, orders)

    private fun assertNothingOrdered() {
        assertEquals(0, queries.selectOrders().executeAsList().size)
        assertEquals(2, queries.selectCart().executeAsList().size)
    }

    @Test
    fun `two variants of one product become two order lines`() = runTest {
        val repository = repository { ids -> StockResult.Known(ids.associateWith { 2 }) }
        val summary = repository.summary()
        assertEquals(listOf("Ink · Standard", "Natural · Large"), summary.lines.map { it.variantLabel })
        assertEquals(11800, summary.subtotal?.minor)

        repository.rememberDraft(draft)
        val order = assertIs<CheckoutResult.Ok>(repository.placeOrder(draft)).order
        assertEquals(11800, order.total.minor)
        assertNull(repository.rememberedDraft())
        val lines = queries.selectOrderLines(order.id.value).executeAsList()
        assertEquals(
            listOf("sku-11-ink-standard" to 1L, "sku-11-natural-large" to 2L),
            lines.map { it.variantId to it.quantity },
        )
        assertEquals(0, queries.selectCart().executeAsList().size)
    }

    @Test
    fun `an order above stock is refused and keeps the cart`() = runTest {
        val repository = repository { ids -> StockResult.Known(ids.associateWith { 1 }) }
        repository.rememberDraft(draft)
        val refused = assertIs<CheckoutResult.StockChanged>(repository.placeOrder(draft))
        assertEquals(listOf(null, StockProblem.OnlyLeft(1)), refused.summary.lines.map { it.stockProblem })
        assertEquals(refused.summary, repository.checkStock(repository.summary()))
        assertEquals(draft, repository.rememberedDraft())
        assertNothingOrdered()
    }

    @Test
    fun `an order the store does not accept is refused`() = runTest {
        val refusing = object : OrderApi {
            override suspend fun accepts(quantities: Map<String, Int>) = ApiResult.Success(false)
        }
        val levels = ArrayDeque(listOf(2, 1))
        val repository = repository(refusing) { ids ->
            val level = levels.removeFirst()
            StockResult.Known(ids.associateWith { level })
        }
        val refused = assertIs<CheckoutResult.StockChanged>(repository.placeOrder(draft))
        assertEquals(StockProblem.OnlyLeft(1), refused.summary.lines.last().stockProblem)
        assertNothingOrdered()
    }

    @Test
    fun `an order is not placed when stock cannot be read`() = runTest {
        val repository = repository { StockResult.Failed(AppError.Offline) }
        assertEquals(CheckoutResult.Err(AppError.Offline), repository.placeOrder(draft))
        assertNothingOrdered()
    }
}
