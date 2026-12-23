package dev.imranishaq.commerce.android.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.imranishaq.commerce.core.designsystem.ColorRoles
import dev.imranishaq.commerce.core.designsystem.ColorToken
import dev.imranishaq.commerce.core.designsystem.Spacing
import dev.imranishaq.commerce.core.designsystem.TypeRoles
import dev.imranishaq.commerce.core.model.Money
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

fun ColorToken.compose(dark: Boolean): Color = Color(if (dark) darkArgb else lightArgb)

@Composable
fun CommerceTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val scheme = if (dark) {
        darkColorScheme(
            background = ColorRoles.background.compose(true),
            surface = ColorRoles.surface.compose(true),
            primary = ColorRoles.accent.compose(true),
            onPrimary = ColorRoles.onAccent.compose(true),
            error = ColorRoles.danger.compose(true),
            onBackground = ColorRoles.textPrimary.compose(true),
            onSurface = ColorRoles.textPrimary.compose(true),
        )
    } else {
        lightColorScheme(
            background = ColorRoles.background.compose(false),
            surface = ColorRoles.surface.compose(false),
            primary = ColorRoles.accent.compose(false),
            onPrimary = ColorRoles.onAccent.compose(false),
            error = ColorRoles.danger.compose(false),
            onBackground = ColorRoles.textPrimary.compose(false),
            onSurface = ColorRoles.textPrimary.compose(false),
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

object CommerceType {
    val display = TextStyle(fontSize = TypeRoles.display.sizeSp.sp, fontWeight = FontWeight.Bold)
    val headline = TextStyle(fontSize = TypeRoles.headline.sizeSp.sp, fontWeight = FontWeight.Medium)
    val title = TextStyle(fontSize = TypeRoles.title.sizeSp.sp, fontWeight = FontWeight.Medium)
    val body = TextStyle(fontSize = TypeRoles.body.sizeSp.sp, fontWeight = FontWeight.Normal)
    val bodySmall = TextStyle(fontSize = TypeRoles.bodySmall.sizeSp.sp)
    val label = TextStyle(fontSize = TypeRoles.label.sizeSp.sp, fontWeight = FontWeight.Medium)
}

object CommerceSpace {
    val sm = Spacing.sm.dp
    val md = Spacing.md.dp
    val lg = Spacing.lg.dp
    val xl = Spacing.xl.dp
}

fun formatMoney(money: Money): String {
    val format = NumberFormat.getCurrencyInstance(Locale.getDefault())
    format.currency = Currency.getInstance(money.currency)
    val fraction = format.currency?.defaultFractionDigits ?: 2
    val major = money.minor.toDouble() / Math.pow(10.0, fraction.toDouble())
    return format.format(major)
}
