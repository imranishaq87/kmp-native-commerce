package dev.imranishaq.commerce.android.feature.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.android.designsystem.ProductImage
import dev.imranishaq.commerce.feature.catalog.presenter.OptionChoices
import dev.imranishaq.commerce.feature.catalog.presenter.OptionValue

/** A sold-out value stays selectable, so the shopper can still see it. */
@Composable
internal fun OptionPicker(choices: OptionChoices, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(CommerceSpace.sm)) {
        Row(horizontalArrangement = Arrangement.spacedBy(CommerceSpace.xs)) {
            Text(stringResource(R.string.option_title, choices.name), style = CommerceType.bodyStrong)
            Text(choices.selected, color = MaterialTheme.colorScheme.onSurfaceVariant, style = CommerceType.body)
        }
        FlowRow(
            Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(CommerceSpace.sm),
            verticalArrangement = Arrangement.spacedBy(CommerceSpace.sm),
        ) {
            choices.values.forEach { OptionButton(it) { onSelect(it.value) } }
        }
    }
}

@Composable
private fun OptionButton(option: OptionValue, onClick: () -> Unit) {
    val outline = if (option.selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val description = if (option.inStock) option.value else stringResource(R.string.option_sold_out, option.value)
    Surface(
        Modifier
            .clip(MaterialTheme.shapes.medium)
            .selectable(option.selected, role = Role.RadioButton, onClick = onClick),
        MaterialTheme.shapes.medium,
        border = BorderStroke(if (option.selected) 2.dp else 1.dp, outline),
    ) {
        Row(
            Modifier.heightIn(min = 48.dp).padding(horizontal = CommerceSpace.md, vertical = CommerceSpace.xs),
            Arrangement.spacedBy(CommerceSpace.sm),
            Alignment.CenterVertically,
        ) {
            option.imageKey?.let { ProductImage(it, Modifier.size(40.dp), shape = MaterialTheme.shapes.small) }
            Text(
                option.value,
                Modifier.clearAndSetSemantics { contentDescription = description },
                color = with(MaterialTheme.colorScheme) { if (option.inStock) onSurface else onSurfaceVariant },
                style = CommerceType.bodySmallStrong,
                textDecoration = if (option.inStock) null else TextDecoration.LineThrough,
            )
        }
    }
}
