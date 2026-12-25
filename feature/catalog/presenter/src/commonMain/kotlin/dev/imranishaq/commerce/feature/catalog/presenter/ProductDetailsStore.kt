package dev.imranishaq.commerce.feature.catalog.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Freshness
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.catalog.api.CatalogResult
import dev.imranishaq.commerce.feature.catalog.domain.LoadProductUseCase
import dev.imranishaq.commerce.feature.catalog.model.Product
import dev.imranishaq.commerce.feature.catalog.model.ProductOption
import dev.imranishaq.commerce.feature.catalog.model.ProductVariant
import dev.imranishaq.commerce.feature.catalog.model.discountPercent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class ProductDetailsState(
    val product: Product? = null,
    val variant: ProductVariant? = null,
    val freshness: Freshness = Freshness.Network,
    val phase: ScreenPhase = ScreenPhase.Idle,
) {
    val discountPercent: Int? get() = variant?.discountPercent

    val choices: List<OptionChoices>
        get() {
            val product = product ?: return emptyList()
            val chosen = variant?.values ?: return emptyList()
            return product.options.mapIndexed { index, option -> product.choices(option, index, chosen) }
        }
}

/** One option as a picker shows it. */
data class OptionChoices(
    val name: String,
    val selected: String,
    val values: List<OptionValue>,
)

/**
 * [inStock] tells whether the value can be bought with the other current choices. [imageKey] is set
 * when each value of the option has its own picture.
 */
data class OptionValue(
    val value: String,
    val selected: Boolean,
    val inStock: Boolean,
    val imageKey: String?,
)

sealed interface ProductDetailsIntent {
    data object Appear : ProductDetailsIntent
    data object Retry : ProductDetailsIntent
    data class Loaded(val product: Product, val freshness: Freshness) : ProductDetailsIntent
    data class Failed(val error: AppError) : ProductDetailsIntent
    data class OptionSelected(val name: String, val value: String) : ProductDetailsIntent
    data object AddToCart : ProductDetailsIntent
    data object ToggleWishlist : ProductDetailsIntent
}

sealed interface ProductDetailsEffect {
    data class AddToCart(val product: Product, val variant: ProductVariant) : ProductDetailsEffect
    data class ToggleWishlist(val product: Product) : ProductDetailsEffect
}

internal sealed interface ProductDetailsCommand {
    data object Load : ProductDetailsCommand
}

/** [requestedId] names a product or a variant. A variant opens with its own options selected. */
internal fun productDetailsReducer(requestedId: ProductId) =
    Reducer<ProductDetailsState, ProductDetailsIntent, ProductDetailsCommand, ProductDetailsEffect> { state, intent ->
        when (intent) {
            ProductDetailsIntent.Appear, ProductDetailsIntent.Retry ->
                ReduceResult(state.copy(phase = ScreenPhase.Loading), commands = listOf(ProductDetailsCommand.Load))
            is ProductDetailsIntent.Loaded -> ReduceResult(
                state.copy(
                    product = intent.product,
                    variant = intent.product.initialVariant(state.variant?.id ?: VariantId(requestedId.value)),
                    freshness = intent.freshness,
                    phase = ScreenPhase.Content,
                ),
            )
            is ProductDetailsIntent.Failed -> ReduceResult(state.copy(phase = ScreenPhase.Failed(intent.error)))
            is ProductDetailsIntent.OptionSelected -> ReduceResult(state.select(intent.name, intent.value))
            ProductDetailsIntent.AddToCart -> {
                val variant = state.variant?.takeIf { it.inStock }
                val effect = variant?.let { v -> state.product?.let { ProductDetailsEffect.AddToCart(it, v) } }
                ReduceResult(state, effects = listOfNotNull(effect))
            }
            ProductDetailsIntent.ToggleWishlist ->
                ReduceResult(state, effects = listOfNotNull(state.product?.let(ProductDetailsEffect::ToggleWishlist)))
        }
    }

/** A reload keeps the shopper's choice, so [wanted] is the current variant when there is one. */
private fun Product.initialVariant(wanted: VariantId): ProductVariant? =
    variants.firstOrNull { it.id == wanted } ?: variants.firstOrNull { it.inStock } ?: variants.firstOrNull()

/** Moves to the closest variant with [value] when the exact combination is not sold. */
private fun ProductDetailsState.select(name: String, value: String): ProductDetailsState {
    val index = product?.options?.indexOfFirst { it.name == name } ?: return this
    val chosen = variant?.values?.takeIf { index in it.indices } ?: return this
    val wanted = chosen.withValue(index, value)
    val next = product.variants
        .filter { it.values[index] == value }
        .maxByOrNull { candidate -> candidate.values.zip(wanted).count { (a, b) -> a == b } }
    return if (next == null) this else copy(variant = next)
}

private fun Product.choices(option: ProductOption, index: Int, chosen: List<String>): OptionChoices {
    val images = option.values.map { value -> variants.firstOrNull { it.values[index] == value }?.imageKey }
    val showImages = images.size > 1 && images.toSet().size == images.size
    return OptionChoices(
        name = option.name,
        selected = chosen[index],
        values = option.values.mapIndexed { position, value ->
            val wanted = chosen.withValue(index, value)
            OptionValue(
                value = value,
                selected = value == chosen[index],
                inStock = variants.any { it.values == wanted && it.inStock },
                imageKey = images[position].takeIf { showImages },
            )
        },
    )
}

private fun List<String>.withValue(index: Int, value: String): List<String> =
    mapIndexed { position, current -> if (position == index) value else current }

class ProductDetailsStore(
    private val productId: ProductId,
    loadProduct: LoadProductUseCase,
) : Store<ProductDetailsState, ProductDetailsIntent, ProductDetailsEffect> {
    private val store = MviStore(
        initialState = ProductDetailsState(),
        reducer = productDetailsReducer(productId),
        commandHandler = { _, dispatch ->
            try {
                when (val result = loadProduct(productId)) {
                    is CatalogResult.Ok -> dispatch(ProductDetailsIntent.Loaded(result.value, result.freshness))
                    is CatalogResult.Err -> dispatch(ProductDetailsIntent.Failed(result.error))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            }
        },
    )

    override val state: StateFlow<ProductDetailsState> = store.state
    override val effects: Flow<ProductDetailsEffect> = store.effects
    override fun dispatch(intent: ProductDetailsIntent) = store.dispatch(intent)
    override fun close() = store.close()
}
