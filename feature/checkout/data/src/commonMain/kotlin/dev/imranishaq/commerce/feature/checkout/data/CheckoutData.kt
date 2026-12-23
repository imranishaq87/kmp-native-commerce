package dev.imranishaq.commerce.feature.checkout.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.network.HttpStatusException
import dev.imranishaq.commerce.core.network.MockScenario
import dev.imranishaq.commerce.core.network.MockScenarioFixture
import dev.imranishaq.commerce.core.network.runApiCall
import dev.imranishaq.commerce.core.security.EpochClock
import dev.imranishaq.commerce.feature.checkout.api.CheckoutRepository
import dev.imranishaq.commerce.feature.checkout.api.CheckoutResult
import dev.imranishaq.commerce.feature.checkout.model.CheckoutDraft
import dev.imranishaq.commerce.feature.checkout.model.PlacedOrder
import org.koin.core.module.Module
import org.koin.dsl.module

internal class CheckoutRepositoryImpl(
    private val database: CommerceDatabase,
    private val clock: EpochClock,
    private val scenario: MockScenario,
) : CheckoutRepository {
    override suspend fun cartItemCount(): Int =
        database.commerceQueries.selectCart().executeAsList().sumOf { it.quantity.toInt() }

    override suspend fun placeOrder(draft: CheckoutDraft): CheckoutResult {
        val lines = database.commerceQueries.selectCart().executeAsList()
        if (lines.isEmpty()) return CheckoutResult.Err(AppError.Unexpected)
        val currency = lines.first().currency
        val total = lines.sumOf { it.priceMinor * it.quantity }
        val fixture = MockScenarioFixture(
            scenario = scenario,
            successBody = """{"ok":true}""",
            emptyBody = """{"ok":true}""",
            validationBody = """{"fields":[{"field":"address","code":"address.tooShort"}]}""",
        )
        val remote = runApiCall(retryReads = false) {
            val response = fixture.execute()
            if (response.status !in 200..299) throw HttpStatusException(response.status, response.body)
            response.body
        }
        if (remote is ApiResult.Failure) return CheckoutResult.Err(remote.error)
        val orderId = "order-${clock.nowEpochSeconds()}"
        database.commerceQueries.insertOrder(orderId, total, currency, clock.nowEpochSeconds())
        lines.forEach { line ->
            database.commerceQueries.insertOrderLine(
                orderId,
                line.productId,
                line.title,
                line.priceMinor,
                line.currency,
                line.quantity,
            )
        }
        database.commerceQueries.clearCart()
        return CheckoutResult.Ok(PlacedOrder(OrderId(orderId), Money(total, currency)))
    }
}

fun checkoutDataModule(scenario: MockScenario = MockScenario.Success): Module = module {
    single<CheckoutRepository> {
        CheckoutRepositoryImpl(get(), get<dev.imranishaq.commerce.core.security.EpochClock>(), scenario)
    }
}
