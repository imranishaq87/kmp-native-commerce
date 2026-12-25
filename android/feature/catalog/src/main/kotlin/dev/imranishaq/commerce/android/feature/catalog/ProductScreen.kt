package dev.imranishaq.commerce.android.feature.catalog

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.BottomActions
import dev.imranishaq.commerce.android.designsystem.CommerceIcon
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceTopBar
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.android.designsystem.DiscountBadge
import dev.imranishaq.commerce.android.designsystem.ErrorView
import dev.imranishaq.commerce.android.designsystem.HeartButton
import dev.imranishaq.commerce.android.designsystem.Price
import dev.imranishaq.commerce.android.designsystem.PrimaryButton
import dev.imranishaq.commerce.android.designsystem.ProductImage
import dev.imranishaq.commerce.android.designsystem.R as DsR
import dev.imranishaq.commerce.android.designsystem.Rating
import dev.imranishaq.commerce.android.designsystem.SecondaryButton
import dev.imranishaq.commerce.android.designsystem.SectionCard
import dev.imranishaq.commerce.android.designsystem.Skeleton
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.catalog.model.Product
import dev.imranishaq.commerce.feature.catalog.model.ProductVariant
import dev.imranishaq.commerce.feature.catalog.presenter.ProductDetailsEffect
import dev.imranishaq.commerce.feature.catalog.presenter.ProductDetailsIntent
import dev.imranishaq.commerce.feature.catalog.presenter.ProductDetailsState
import dev.imranishaq.commerce.feature.catalog.presenter.ProductDetailsStore

class ProductViewModel(id: String) : ViewModel() {
    val store: ProductDetailsStore = CommerceBootstrap.productStore(id)
    override fun onCleared() = store.close()
}

data class ProductActions(
    val onBack: () -> Unit,
    val onViewCart: () -> Unit,
    val onAddToCart: (Product, ProductVariant) -> Unit,
    val onToggleSaved: (Product) -> Unit,
)

/**
 * [productId] names a product or one of its variants. [isSaved] and [inCart] come from the shell
 * because the catalog does not know those features.
 */
@Composable
fun ProductRoute(
    productId: String,
    isSaved: (ProductId) -> Boolean,
    inCart: (VariantId) -> Int,
    actions: ProductActions,
) {
    val store = viewModel(key = productId) { ProductViewModel(productId) }.store
    val state by store.state.collectAsStateWithLifecycle()
    LaunchedEffect(store) {
        store.dispatch(ProductDetailsIntent.Appear)
        store.effects.collect { effect ->
            when (effect) {
                is ProductDetailsEffect.AddToCart -> actions.onAddToCart(effect.product, effect.variant)
                is ProductDetailsEffect.ToggleWishlist -> actions.onToggleSaved(effect.product)
            }
        }
    }
    Scaffold(
        topBar = {
            CommerceTopBar("", actions.onBack) {
                state.product?.let { product ->
                    HeartButton(isSaved(product.id), { store.dispatch(ProductDetailsIntent.ToggleWishlist) })
                }
            }
        },
        bottomBar = {
            state.variant?.let { variant ->
                PurchaseBar(variant.inStock, inCart(variant.id), actions.onViewCart) {
                    store.dispatch(ProductDetailsIntent.AddToCart)
                }
            }
        },
    ) { padding ->
        val phase = state.phase
        val product = state.product
        val variant = state.variant
        when {
            product != null && variant != null -> ProductContent(product, variant, state, Modifier.padding(padding)) {
                name, value -> store.dispatch(ProductDetailsIntent.OptionSelected(name, value))
            }
            phase is ScreenPhase.Failed ->
                ErrorView(phase.error, { store.dispatch(ProductDetailsIntent.Retry) }, Modifier.padding(padding))
            else -> ProductSkeleton(Modifier.padding(padding))
        }
    }
}

@Composable
private fun ProductContent(
    product: Product,
    variant: ProductVariant,
    state: ProductDetailsState,
    modifier: Modifier,
    onSelect: (String, String) -> Unit,
) {
    val details = product.details
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(CommerceSpace.lg),
        verticalArrangement = Arrangement.spacedBy(CommerceSpace.md),
    ) {
        Box {
            ProductImage(
                variant.imageKey,
                Modifier.fillMaxWidth().aspectRatio(1f),
                contentDescription = product.title,
                shape = MaterialTheme.shapes.large,
            )
            state.discountPercent?.let { DiscountBadge(it, Modifier.padding(CommerceSpace.md)) }
        }
        Text(product.title, Modifier.padding(top = CommerceSpace.sm), style = CommerceType.headline)
        Row(
            Modifier.fillMaxWidth(),
            Arrangement.SpaceBetween,
            Alignment.CenterVertically,
        ) {
            Price(variant.price, variant.compareAtPrice)
            if (details.reviewCount > 0) Row(horizontalArrangement = Arrangement.spacedBy(CommerceSpace.xs)) {
                Rating(details.rating)
                Text(
                    pluralStringResource(R.plurals.review_count, details.reviewCount, details.reviewCount),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = CommerceType.label,
                )
            }
        }
        Text(product.description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = CommerceType.body)
        state.choices.forEach { OptionPicker(it) { value -> onSelect(it.name, value) } }
        if (details.highlights.isNotEmpty()) SectionCard {
            Text(stringResource(R.string.product_details), style = CommerceType.bodyStrong)
            details.highlights.forEach { InfoRow(DsR.drawable.ic_check, it) }
        }
        SectionCard {
            InfoRow(DsR.drawable.ic_truck, stringResource(R.string.product_delivery))
            InfoRow(DsR.drawable.ic_box, stringResource(R.string.product_returns))
        }
    }
}

@Composable
private fun InfoRow(@DrawableRes icon: Int, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(CommerceSpace.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CommerceIcon(icon, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Text(text, style = CommerceType.bodySmall)
    }
}

@Composable
private fun PurchaseBar(inStock: Boolean, inCart: Int, onViewCart: () -> Unit, onAdd: () -> Unit) {
    BottomActions(clearsNavigationBar = true) {
        if (inCart > 0) {
            Text(
                pluralStringResource(R.plurals.in_cart, inCart, inCart),
                color = MaterialTheme.colorScheme.primary,
                style = CommerceType.bodySmallStrong,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
            if (inCart > 0) SecondaryButton(stringResource(R.string.view_cart), onViewCart, Modifier.weight(1f))
            PrimaryButton(
                stringResource(if (inStock) R.string.add_to_cart else R.string.out_of_stock),
                onAdd,
                Modifier.weight(1f),
                enabled = inStock,
            )
        }
    }
}

@Composable
private fun ProductSkeleton(modifier: Modifier) {
    Column(modifier.padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Skeleton(Modifier.fillMaxWidth().aspectRatio(1f))
        Skeleton(Modifier.fillMaxWidth().height(28.dp))
        Skeleton(Modifier.width(120.dp).height(20.dp))
    }
}
