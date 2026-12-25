package dev.imranishaq.commerce.android.designsystem


import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.imranishaq.commerce.core.designsystem.ColorRoles
import dev.imranishaq.commerce.core.designsystem.ColorToken
import dev.imranishaq.commerce.core.designsystem.Radii
import dev.imranishaq.commerce.core.designsystem.Spacing
import dev.imranishaq.commerce.core.designsystem.TypeRoles
import dev.imranishaq.commerce.core.model.Money
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

fun ColorToken.compose(dark: Boolean): Color = Color(if (dark) darkArgb else lightArgb)

/** Resolves a token that has no Material role, such as success or warning. */
@Composable
fun ColorToken.current(): Color = compose(isSystemInDarkTheme())

/** Maps every Material role a component reads, so no default Material color shows. */
private fun ColorScheme.withTokens(dark: Boolean): ColorScheme {
    val background = ColorRoles.background.compose(dark)
    val surface = ColorRoles.surface.compose(dark)
    val variant = ColorRoles.surfaceVariant.compose(dark)
    val text = ColorRoles.textPrimary.compose(dark)
    val container = ColorRoles.accentContainer.compose(dark)
    val onContainer = ColorRoles.onAccentContainer.compose(dark)
    return copy(
        primary = ColorRoles.accent.compose(dark),
        onPrimary = ColorRoles.onAccent.compose(dark),
        primaryContainer = container,
        onPrimaryContainer = onContainer,
        secondary = ColorRoles.accent.compose(dark),
        onSecondary = ColorRoles.onAccent.compose(dark),
        secondaryContainer = container,
        onSecondaryContainer = onContainer,
        background = background,
        onBackground = text,
        surface = surface,
        onSurface = text,
        surfaceVariant = variant,
        onSurfaceVariant = ColorRoles.textSecondary.compose(dark),
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = variant,
        surfaceTint = surface,
        outline = ColorRoles.border.compose(dark),
        outlineVariant = ColorRoles.divider.compose(dark),
        error = ColorRoles.danger.compose(dark),
        onError = ColorRoles.onDanger.compose(dark),
        scrim = ColorRoles.scrim.compose(dark),
    )
}

@Composable
fun CommerceTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val base = if (dark) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        colorScheme = base.withTokens(dark),
        typography = commerceTypography,
        shapes = Shapes(
            small = RoundedCornerShape(Radii.md.dp),
            medium = RoundedCornerShape(Radii.lg.dp),
            large = RoundedCornerShape(Radii.xl.dp),
        ),
        content = content,
    )
}

private fun TypeRoles.Role.compose() = TextStyle(
    fontSize = sizeSp.sp,
    fontWeight = FontWeight(weight),
    lineHeight = lineHeight.em,
)

object CommerceType {
    val display = TypeRoles.display.compose()
    val headline = TypeRoles.headline.compose()
    val title = TypeRoles.title.compose()
    val body = TypeRoles.body.compose()
    val bodyStrong = body.copy(fontWeight = FontWeight.Medium)
    val bodySmall = TypeRoles.bodySmall.compose()
    val bodySmallStrong = bodySmall.copy(fontWeight = FontWeight.Medium)
    val label = TypeRoles.label.compose()
}

private val commerceTypography = Typography(
    headlineMedium = CommerceType.headline,
    titleLarge = CommerceType.title,
    bodyLarge = CommerceType.body,
    bodyMedium = CommerceType.bodySmall,
    bodySmall = CommerceType.label,
    labelLarge = CommerceType.bodyStrong,
    labelMedium = CommerceType.label,
)

object CommerceSpace {
    val xs = Spacing.xs.dp
    val sm = Spacing.sm.dp
    val md = Spacing.md.dp
    val lg = Spacing.lg.dp
    val xl = Spacing.xl.dp
    val xxl = Spacing.xxl.dp
    val xxxl = Spacing.xxxl.dp
}

fun formatMoney(money: Money): String {
    val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
    format.currency = Currency.getInstance(money.currency)
    val fraction = format.currency?.defaultFractionDigits ?: 2
    return format.format(money.minor.toBigDecimal().movePointLeft(fraction))
}
