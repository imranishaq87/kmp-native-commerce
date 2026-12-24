package dev.imranishaq.commerce.feature.wishlist.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.database.observeList
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.feature.wishlist.api.WishlistRepository
import dev.imranishaq.commerce.feature.wishlist.model.WishlistSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.module.Module
import org.koin.dsl.module

internal class WishlistRepositoryImpl(
    private val database: CommerceDatabase,
) : WishlistRepository {
    private val queries = database.commerceQueries

    override fun observe(): Flow<List<WishlistSnapshot>> = queries.selectWishlist().observeList().map { rows ->
        rows.map { WishlistSnapshot(ProductId(it.productId), it.title, Money(it.priceMinor, it.currency), it.imageKey) }
    }

    override suspend fun toggle(snapshot: WishlistSnapshot) = database.transaction {
        val id = snapshot.id.value
        if (queries.selectWishlist().executeAsList().any { it.productId == id }) {
            queries.deleteWishlist(id)
        } else {
            queries.upsertWishlist(id, snapshot.title, snapshot.price.minor, snapshot.price.currency, snapshot.imageKey)
        }
    }
}

fun wishlistDataModule(): Module = module {
    single<WishlistRepository> { WishlistRepositoryImpl(get()) }
}
