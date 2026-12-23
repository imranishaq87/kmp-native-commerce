package dev.imranishaq.commerce.android.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.feature.profile.presenter.ProfileEffect
import dev.imranishaq.commerce.feature.profile.presenter.ProfileIntent
import dev.imranishaq.commerce.feature.profile.presenter.ProfileStore

class ProfileViewModel : ViewModel() {
    val store: ProfileStore = CommerceBootstrap.profileStore()
    override fun onCleared() { store.close() }
}

@Composable
fun ProfileRoute(onOrders: () -> Unit, onLoggedOut: () -> Unit, viewModel: ProfileViewModel = viewModel()) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel.store) {
        viewModel.store.dispatch(ProfileIntent.Appear)
        viewModel.store.effects.collect {
            when (it) {
                ProfileEffect.OpenOrders -> onOrders()
                ProfileEffect.LoggedOut -> onLoggedOut()
                ProfileEffect.OpenSettings -> Unit
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text("Profile", style = CommerceType.headline)
        Text(state.email, style = CommerceType.body)
        OutlinedTextField(state.draftName, { viewModel.store.dispatch(ProfileIntent.NameChanged(it)) }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { viewModel.store.dispatch(ProfileIntent.Save) }) { Text("Save") }
        Button(onClick = { viewModel.store.dispatch(ProfileIntent.OpenOrders) }) { Text("Orders") }
        Button(onClick = { viewModel.store.dispatch(ProfileIntent.Logout) }) { Text("Log out") }
    }
}
