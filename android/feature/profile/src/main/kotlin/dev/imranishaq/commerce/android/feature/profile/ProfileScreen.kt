package dev.imranishaq.commerce.android.feature.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.CommerceIcon
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceTextField
import dev.imranishaq.commerce.android.designsystem.CommerceTopBar
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.android.designsystem.PrimaryButton
import dev.imranishaq.commerce.android.designsystem.R as DsR
import dev.imranishaq.commerce.android.designsystem.SecondaryButton
import dev.imranishaq.commerce.android.designsystem.SectionCard
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.feature.profile.presenter.ProfileEffect
import dev.imranishaq.commerce.feature.profile.presenter.ProfileIntent
import dev.imranishaq.commerce.feature.profile.presenter.ProfileState
import dev.imranishaq.commerce.feature.profile.presenter.ProfileStore

class ProfileViewModel : ViewModel() {
    val store: ProfileStore = CommerceBootstrap.profileStore()
    override fun onCleared() = store.close()
}

/** The shell shows login when the session ends, so logout needs no callback. */
@Composable
fun ProfileRoute(onOrders: () -> Unit, onWishlist: () -> Unit, viewModel: ProfileViewModel = viewModel()) {
    val store = viewModel.store
    val state by store.state.collectAsStateWithLifecycle()
    var confirmsLogout by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(store) {
        store.dispatch(ProfileIntent.Appear)
        store.effects.collect { if (it == ProfileEffect.OpenOrders) onOrders() }
    }
    Scaffold(
        topBar = { CommerceTopBar(stringResource(R.string.profile_title)) },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(CommerceSpace.lg),
            verticalArrangement = Arrangement.spacedBy(CommerceSpace.lg),
        ) {
            Identity(state)
            SectionCard {
                MenuRow(DsR.drawable.ic_box, stringResource(R.string.profile_orders)) {
                    store.dispatch(ProfileIntent.OpenOrders)
                }
                HorizontalDivider()
                MenuRow(DsR.drawable.ic_heart, stringResource(R.string.profile_wishlist), onWishlist)
            }
            SectionCard {
                Text(stringResource(R.string.profile_details), style = CommerceType.title)
                CommerceTextField(
                    stringResource(R.string.profile_name),
                    state.draftName,
                    { store.dispatch(ProfileIntent.NameChanged(it)) },
                )
                PrimaryButton(
                    stringResource(R.string.profile_save),
                    { store.dispatch(ProfileIntent.Save) },
                    Modifier.fillMaxWidth(),
                    enabled = state.canSave,
                )
            }
            SecondaryButton(stringResource(R.string.profile_logout), { confirmsLogout = true }, Modifier.fillMaxWidth())
        }
    }
    if (confirmsLogout) {
        LogoutDialog({ confirmsLogout = false }) { store.dispatch(ProfileIntent.Logout) }
    }
}

@Composable
private fun Identity(state: ProfileState) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(CommerceSpace.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(64.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
            Alignment.Center,
        ) {
            Text(
                state.name.take(1).uppercase(),
                color = MaterialTheme.colorScheme.onPrimary,
                style = CommerceType.headline,
            )
        }
        Column {
            Text(state.name, style = CommerceType.title)
            Text(state.email, color = MaterialTheme.colorScheme.onSurfaceVariant, style = CommerceType.bodySmall)
        }
    }
}

@Composable
private fun MenuRow(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 48.dp),
        Arrangement.spacedBy(CommerceSpace.md),
        Alignment.CenterVertically,
    ) {
        CommerceIcon(icon, tint = MaterialTheme.colorScheme.primary)
        Text(label, Modifier.weight(1f), style = CommerceType.body)
        CommerceIcon(DsR.drawable.ic_chevron, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LogoutDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.logout_title)) },
        text = { Text(stringResource(R.string.logout_body)) },
        confirmButton = {
            TextButton(onConfirm) {
                Text(stringResource(R.string.profile_logout), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.logout_cancel)) } },
    )
}
