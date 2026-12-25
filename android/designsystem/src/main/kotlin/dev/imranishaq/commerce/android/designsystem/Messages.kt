package dev.imranishaq.commerce.android.designsystem


import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.imranishaq.commerce.core.model.AppError

data class MessageAction(val label: String, val onClick: () -> Unit)

/** Centered icon, sentence, and optional next step, for empty and failed screens. */
@Composable
fun MessageView(
    @DrawableRes icon: Int,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: MessageAction? = null,
) {
    Column(
        modifier.fillMaxSize().padding(CommerceSpace.xxl),
        verticalArrangement = Arrangement.spacedBy(CommerceSpace.sm, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(80.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            Alignment.Center,
        ) { CommerceIcon(icon, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer) }
        Text(title, Modifier.padding(top = CommerceSpace.sm), style = CommerceType.title, textAlign = TextAlign.Center)
        Text(
            body,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = CommerceType.body,
            textAlign = TextAlign.Center,
        )
        action?.let { PrimaryButton(it.label, it.onClick, Modifier.padding(top = CommerceSpace.md)) }
    }
}

@Composable
fun ErrorView(error: AppError, onRetry: () -> Unit, modifier: Modifier = Modifier) = MessageView(
    icon = R.drawable.ic_box,
    title = stringResource(R.string.error_title),
    body = errorText(error),
    modifier = modifier,
    action = MessageAction(stringResource(R.string.error_retry), onRetry),
)

@Composable
fun errorText(error: AppError): String = stringResource(
    when (error) {
        AppError.Offline -> R.string.error_offline
        AppError.Timeout -> R.string.error_timeout
        AppError.Unauthorized -> R.string.error_unauthorized
        AppError.NotFound -> R.string.error_not_found
        is AppError.Validation -> R.string.error_validation
        AppError.Unexpected -> R.string.error_unexpected
    },
)

@Composable
fun fieldErrorText(code: String): String = stringResource(
    when (code) {
        "email.invalid" -> R.string.field_email_invalid
        "password.tooShort" -> R.string.field_password_short
        "name.tooShort" -> R.string.field_name_short
        "street.tooShort" -> R.string.field_street_short
        "city.tooShort" -> R.string.field_city_short
        "postalCode.tooShort" -> R.string.field_postal_short
        else -> R.string.field_unknown
    },
)
