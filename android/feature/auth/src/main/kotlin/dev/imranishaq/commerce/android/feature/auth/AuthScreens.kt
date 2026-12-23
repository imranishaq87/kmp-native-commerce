package dev.imranishaq.commerce.android.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.auth.presenter.LoginEffect
import dev.imranishaq.commerce.feature.auth.presenter.LoginIntent
import dev.imranishaq.commerce.feature.auth.presenter.LoginStore
import dev.imranishaq.commerce.feature.auth.presenter.SignupEffect
import dev.imranishaq.commerce.feature.auth.presenter.SignupIntent
import dev.imranishaq.commerce.feature.auth.presenter.SignupStore

class LoginViewModel : ViewModel() {
    val store: LoginStore = CommerceBootstrap.loginStore()
    override fun onCleared() { store.close() }
}

class SignupViewModel : ViewModel() {
    val store: SignupStore = CommerceBootstrap.signupStore()
    override fun onCleared() { store.close() }
}

@Composable
fun LoginRoute(onSignedIn: () -> Unit, onSignup: () -> Unit, viewModel: LoginViewModel = viewModel()) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel.store) {
        viewModel.store.effects.collect { if (it is LoginEffect.SignedIn) onSignedIn() }
    }
    Column(Modifier.fillMaxSize().padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text("Sign in", style = CommerceType.headline)
        Text("Mock fixture login. Any valid email and an 8+ character password succeed.", style = CommerceType.bodySmall)
        OutlinedTextField(state.email, { viewModel.store.dispatch(LoginIntent.EmailChanged(it)) }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        FieldError(state.emailStatus)
        OutlinedTextField(
            state.password,
            { viewModel.store.dispatch(LoginIntent.PasswordChanged(it)) },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        FieldError(state.passwordStatus)
        if (state.phase is ScreenPhase.Failed) Text("Sign-in failed. Try again.", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
        Button(onClick = { viewModel.store.dispatch(LoginIntent.Submit) }, enabled = state.canSubmit, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.phase == ScreenPhase.Loading) "Signing in…" else "Sign in")
        }
        TextButton(onClick = onSignup) { Text("Create an account") }
    }
}

@Composable
fun SignupRoute(onSignedIn: () -> Unit, onLogin: () -> Unit, viewModel: SignupViewModel = viewModel()) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel.store) {
        viewModel.store.effects.collect { if (it is SignupEffect.SignedIn) onSignedIn() }
    }
    Column(Modifier.fillMaxSize().padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text("Create account", style = CommerceType.headline)
        OutlinedTextField(state.name, { viewModel.store.dispatch(SignupIntent.NameChanged(it)) }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
        FieldError(state.nameStatus)
        OutlinedTextField(state.email, { viewModel.store.dispatch(SignupIntent.EmailChanged(it)) }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        FieldError(state.emailStatus)
        OutlinedTextField(
            state.password,
            { viewModel.store.dispatch(SignupIntent.PasswordChanged(it)) },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        FieldError(state.passwordStatus)
        Button(onClick = { viewModel.store.dispatch(SignupIntent.Submit) }, enabled = state.canSubmit, modifier = Modifier.fillMaxWidth()) {
            Text("Sign up")
        }
        TextButton(onClick = onLogin) { Text("Already have an account") }
    }
}

@Composable
private fun FieldError(status: FieldStatus) {
    if (status is FieldStatus.Invalid) Text(status.code, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
}
