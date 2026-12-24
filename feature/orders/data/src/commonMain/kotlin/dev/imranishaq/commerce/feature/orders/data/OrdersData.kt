package dev.imranishaq.commerce.feature.orders.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.database.PlacedOrder
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.feature.orders.api.OrdersRepository
import dev.imranishaq.commerce.feature.orders.model.OrderDetails
import dev.imranishaq.commerce.feature.orders.model.OrderLine
import dev.imranishaq.commerce.feature.orders.model.OrderSummary
import org.koin.core.module.Module
import org.koin.dsl.module

internal class OrdersRepositoryImpl(
    private val database: CommerceDatabase,
) : OrdersRepository {
    private val queries = database.commerceQueries

    override suspend fun orders(): List<OrderSummary> =
        queries.selectOrders().executeAsList().map { it.toSummary(lines(it.id)) }

    override suspend fun order(id: OrderId): OrderDetails? {
        val row = queries.selectOrder(id.value).executeAsOneOrNull() ?: return null
        val lines = lines(row.id)
        return OrderDetails(row.toSummary(lines), lines, row.address, Money(row.shippingMinor, row.currency))
    }

    private fun lines(orderId: String): List<OrderLine> =
        queries.selectOrderLines(orderId).executeAsList().map {
            OrderLine(
                ProductId(it.productId),
                VariantId(it.variantId),
                it.title,
                it.variantLabel,
                Money(it.priceMinor, it.currency),
                it.quantity.toInt(),
                it.imageKey,
            )
        }
}

private fun PlacedOrder.toSummary(lines: List<OrderLine>) = OrderSummary(
    id = OrderId(id),
    total = Money(totalMinor, currency),
    placedAtEpochSeconds = placedAtEpochSeconds,
    itemCount = lines.sumOf { it.quantity },
    imageKeys = lines.map { it.imageKey },
)

fun ordersDataModule(): Module = module {
    single<OrdersRepository> { OrdersRepositoryImpl(get()) }
}
