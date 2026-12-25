package dev.imranishaq.commerce.android.designsystem


import androidx.annotation.DrawableRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

data class FieldOptions(
    val keyboard: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
    val password: Boolean = false,
)

val EmailField = FieldOptions(
    KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next, autoCorrectEnabled = false),
)
val PasswordField = FieldOptions(
    KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done, autoCorrectEnabled = false),
    password = true,
)

/**
 * Text the shopper is editing. The store applies intents on another thread, so its value can be
 * a few keystrokes old. Binding a field to it directly drops characters. While the field has
 * focus the local text wins, and the store's value is adopted only when it does not.
 */
@Composable
private fun rememberEditedText(value: String, focused: Boolean): MutableState<String> {
    val text = rememberSaveable { mutableStateOf(value) }
    LaunchedEffect(value, focused) { if (!focused) text.value = value }
    return text
}

/** The error shows after the field loses focus, so a half-typed value is not reported. */
@Composable
fun CommerceTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorCode: String? = null,
    options: FieldOptions = FieldOptions(),
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    var text by rememberEditedText(value, focused)
    var revealed by remember { mutableStateOf(false) }
    val error = errorCode?.takeIf { !focused }?.let { fieldErrorText(it) }
    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            onValueChange(it)
        },
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        supportingText = error?.let { { Text(it) } },
        isError = error != null,
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = options.keyboard,
        interactionSource = interaction,
        visualTransformation = if (options.password && !revealed) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        trailingIcon = if (options.password) {
            { RevealButton(revealed) { revealed = !revealed } }
        } else {
            null
        },
    )
}

@Composable
private fun RevealButton(revealed: Boolean, onToggle: () -> Unit) {
    IconButton(onToggle) {
        CommerceIcon(
            if (revealed) R.drawable.ic_close else R.drawable.ic_eye,
            contentDescription = stringResource(if (revealed) R.string.password_hide else R.string.password_show),
        )
    }
}

@Composable
fun SearchField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val focusManager = LocalFocusManager.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    var text by rememberEditedText(value, focused)
    val change = { next: String ->
        text = next
        onValueChange(next)
    }
    OutlinedTextField(
        value = text,
        onValueChange = change,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { FieldIcon(R.drawable.ic_search) },
        trailingIcon = if (text.isEmpty()) {
            null
        } else {
            {
                IconButton({ change("") }) {
                    CommerceIcon(R.drawable.ic_close, contentDescription = stringResource(R.string.search_clear))
                }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, autoCorrectEnabled = false),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        interactionSource = interaction,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
private fun FieldIcon(@DrawableRes id: Int) =
    CommerceIcon(id, tint = MaterialTheme.colorScheme.onSurfaceVariant)
