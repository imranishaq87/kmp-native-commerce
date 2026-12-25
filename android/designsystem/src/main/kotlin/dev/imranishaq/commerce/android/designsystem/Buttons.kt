package dev.imranishaq.commerce.android.designsystem


import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val ButtonHeight = 52.dp

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = { if (!loading) onClick() },
        modifier = modifier.heightIn(min = ButtonHeight),
        enabled = enabled || loading,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
        } else {
            Text(text, style = CommerceType.bodyStrong)
        }
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = ButtonHeight),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) { Text(text, style = CommerceType.bodyStrong) }
}

@Composable
fun HeartButton(saved: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onToggle, modifier.size(48.dp)) {
        Box(Modifier.size(36.dp).background(MaterialTheme.colorScheme.surface, CircleShape), Alignment.Center) {
            CommerceIcon(
                if (saved) R.drawable.ic_heart_filled else R.drawable.ic_heart,
                Modifier.size(20.dp),
                stringResource(if (saved) R.string.wishlist_remove else R.string.wishlist_add),
                if (saved) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** At a quantity of one the minus control becomes a remove control. */
@Composable
fun QuantityStepper(quantity: Int, onStep: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val removes = quantity <= 1
        StepButton(
            if (removes) R.drawable.ic_trash else R.drawable.ic_minus,
            stringResource(if (removes) R.string.quantity_remove else R.string.quantity_decrease),
        ) { onStep(-1) }
        Text("$quantity", Modifier.widthIn(min = 24.dp), style = CommerceType.bodyStrong, textAlign = TextAlign.Center)
        StepButton(R.drawable.ic_plus, stringResource(R.string.quantity_increase)) { onStep(1) }
    }
}

@Composable
private fun StepButton(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(48.dp)) { CommerceIcon(icon, Modifier.size(20.dp), label) }
}
