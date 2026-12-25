package dev.imranishaq.commerce.feature.cart.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.database.observeList
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.feature.cart.api.CartRepository
import dev.imranishaq.commerce.feature.cart.model.Cart
import dev.imranishaq.commerce.feature.cart.model.CartLine
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot
import dev.imranishaq.commerce.feature.cart.model.add
import dev.imranishaq.commerce.feature.cart.model.changeQuantity
import dev.imranishaq.commerce.feature.cart.model.stepQuantity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.module.Module
import org.koin.dsl.module
import dev.imranishaq.commerce.core.database.CartLine as CartRow

internal class CartRepositoryImpl(
    private val database: CommerceDatabase,
) : CartRepository {
    private val queries = database.commerceQueries

    override fun observe(): Flow<Cart> = queries.selectCart().observeList().map { it.toCart() }

    override suspend fun add(snapshot: CartProductSnapshot) = edit { it.add(snapshot) }

    override suspend fun stepQuantity(id: VariantId, delta: Int) = edit { it.stepQuantity(id, delta) }

    override suspend fun remove(id: VariantId) = edit { it.changeQuantity(id, 0) }

    /** Reads and writes in one transaction so quick taps cannot overwrite each other. */
    private fun edit(change: (Cart) -> Cart) {
        database.transaction {
            val next = change(queries.selectCart().executeAsList().toCart())
            queries.clearCart()
            next.lines.forEach { line ->
                queries.upsertCart(
                    line.snapshot.variantId.value,
                    line.snapshot.id.value,
                    line.snapshot.title,
                    line.snapshot.variantLabel,
                    line.snapshot.price.minor,
                    line.snapshot.price.currency,
                    line.quantity.toLong(),
                    line.snapshot.imageKey,
                )
            }
        }
    }
}

private fun List<CartRow>.toCart(): Cart = Cart(
    map { row ->
        CartLine(
            snapshot = CartProductSnapshot(
                ProductId(row.productId),
                VariantId(row.variantId),
                row.title,
                row.variantLabel,
                Money(row.priceMinor, row.currency),
                row.imageKey,
            ),
            quantity = row.quantity.toInt(),
        )
    },
)

fun cartDataModule(): Module = module {
    single<CartRepository> { CartRepositoryImpl(get()) }
}
