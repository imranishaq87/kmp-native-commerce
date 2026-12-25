package dev.imranishaq.commerce.android.designsystem


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.imranishaq.commerce.core.designsystem.ColorRoles
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.StockProblem

data class ProductCardModel(
    val title: String,
    val imageKey: String,
    val price: Money,
    val compareAtPrice: Money? = null,
    val discountPercent: Int? = null,
    val rating: Double? = null,
    val hasPriceRange: Boolean = false,
)

@Composable
fun ProductCard(
    model: ProductCardModel,
    saved: Boolean,
    onOpen: () -> Unit,
    onToggleSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onOpen),
        verticalArrangement = Arrangement.spacedBy(CommerceSpace.xs),
    ) {
        Box {
            ProductImage(model.imageKey, Modifier.fillMaxWidth().aspectRatio(1f))
            model.discountPercent?.let { DiscountBadge(it, Modifier.padding(CommerceSpace.sm)) }
            HeartButton(saved, onToggleSaved, Modifier.align(Alignment.TopEnd))
        }
        Text(
            model.title,
            Modifier.padding(top = CommerceSpace.xs),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = CommerceType.bodySmallStrong,
        )
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Price(
                model.price,
                model.compareAtPrice,
                Modifier.weight(1f),
                CommerceType.bodySmall,
                from = model.hasPriceRange,
            )
            model.rating?.let { Rating(it) }
        }
    }
}

/** [from] marks the lowest price of a product whose options cost different amounts. */
@Composable
fun Price(
    price: Money,
    compareAt: Money?,
    modifier: Modifier = Modifier,
    style: TextStyle = CommerceType.title,
    from: Boolean = false,
) {
    // The earlier price moves to its own line when both do not fit.
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(CommerceSpace.xs),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        val reduced = compareAt != null
        Text(
            if (from) stringResource(R.string.price_from, formatMoney(price)) else formatMoney(price),
            color = if (reduced) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            style = style,
        )
        if (compareAt != null) {
            val before = stringResource(R.string.price_before, formatMoney(compareAt))
            Text(
                formatMoney(compareAt),
                Modifier.clearAndSetSemantics { contentDescription = before },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = CommerceType.label,
                textDecoration = TextDecoration.LineThrough,
            )
        }
    }
}

/** The options a shopper chose. Shows nothing for a product without options. */
@Composable
fun VariantLabel(label: String, modifier: Modifier = Modifier) {
    if (label.isEmpty()) return
    Text(label, modifier, color = MaterialTheme.colorScheme.onSurfaceVariant, style = CommerceType.bodySmall)
}

/** Says why a line cannot be ordered as it is. Shows nothing without a [problem]. */
@Composable
fun StockNote(problem: StockProblem?, modifier: Modifier = Modifier) {
    val text = when (problem) {
        null -> return
        StockProblem.SoldOut -> stringResource(R.string.stock_sold_out)
        is StockProblem.OnlyLeft -> stringResource(R.string.stock_only_left, problem.available)
    }
    Text(text, modifier, color = MaterialTheme.colorScheme.error, style = CommerceType.bodySmallStrong)
}

@Composable
fun Rating(rating: Double, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.rating_label, rating)
    Row(
        modifier.clearAndSetSemantics { contentDescription = label },
        Arrangement.spacedBy(2.dp),
        Alignment.CenterVertically,
    ) {
        CommerceIcon(R.drawable.ic_star, Modifier.size(14.dp), tint = ColorRoles.warning.current())
        Text("%.1f".format(rating), style = CommerceType.label)
    }
}

@Composable
fun DiscountBadge(percent: Int, modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.discount_badge, percent),
        modifier
            .background(MaterialTheme.colorScheme.error, MaterialTheme.shapes.small)
            .padding(horizontal = CommerceSpace.sm, vertical = CommerceSpace.xs),
        color = MaterialTheme.colorScheme.onError,
        style = CommerceType.label,
    )
}
