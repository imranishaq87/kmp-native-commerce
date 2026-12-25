package dev.imranishaq.commerce.android.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceTextField
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.android.designsystem.EmailField
import dev.imranishaq.commerce.android.designsystem.PasswordField
import dev.imranishaq.commerce.android.designsystem.PrimaryButton
import dev.imranishaq.commerce.android.designsystem.ProductImage
import dev.imranishaq.commerce.android.designsystem.errorText
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.auth.presenter.LoginIntent
import dev.imranishaq.commerce.feature.auth.presenter.LoginStore
import dev.imranishaq.commerce.feature.auth.presenter.SignupIntent
import dev.imranishaq.commerce.feature.auth.presenter.SignupStore

class LoginViewModel : ViewModel() {
    val store: LoginStore = CommerceBootstrap.loginStore()
    override fun onCleared() = store.close()
}

class SignupViewModel : ViewModel() {
    val store: SignupStore = CommerceBootstrap.signupStore()
    override fun onCleared() = store.close()
}

/** The shell replaces this screen when the session becomes authenticated. */
@Composable
fun LoginRoute(onSignup: () -> Unit, viewModel: LoginViewModel = viewModel()) {
    val store = viewModel.store
    val state by store.state.collectAsStateWithLifecycle()
    AuthLayout(stringResource(R.string.login_title), stringResource(R.string.login_subtitle)) {
        CommerceTextField(
            stringResource(R.string.field_email),
            state.email,
            { store.dispatch(LoginIntent.EmailChanged(it)) },
            errorCode = state.emailStatus.errorCode(),
            options = EmailField,
        )
        CommerceTextField(
            stringResource(R.string.field_password),
            state.password,
            { store.dispatch(LoginIntent.PasswordChanged(it)) },
            errorCode = state.passwordStatus.errorCode(),
            options = PasswordField,
        )
        SubmitButton(stringResource(R.string.login_submit), state.phase, state.canSubmit) {
            store.dispatch(LoginIntent.Submit)
        }
        SwitchPrompt(stringResource(R.string.login_switch), stringResource(R.string.login_switch_action), onSignup)
    }
}

@Composable
fun SignupRoute(onLogin: () -> Unit, viewModel: SignupViewModel = viewModel()) {
    val store = viewModel.store
    val state by store.state.collectAsStateWithLifecycle()
    AuthLayout(stringResource(R.string.signup_title), stringResource(R.string.signup_subtitle)) {
        CommerceTextField(
            stringResource(R.string.field_name),
            state.name,
            { store.dispatch(SignupIntent.NameChanged(it)) },
            errorCode = state.nameStatus.errorCode(),
        )
        CommerceTextField(
            stringResource(R.string.field_email),
            state.email,
            { store.dispatch(SignupIntent.EmailChanged(it)) },
            errorCode = state.emailStatus.errorCode(),
            options = EmailField,
        )
        CommerceTextField(
            stringResource(R.string.field_password),
            state.password,
            { store.dispatch(SignupIntent.PasswordChanged(it)) },
            errorCode = state.passwordStatus.errorCode(),
            options = PasswordField,
        )
        SubmitButton(stringResource(R.string.signup_submit), state.phase, state.canSubmit) {
            store.dispatch(SignupIntent.Submit)
        }
        SwitchPrompt(stringResource(R.string.signup_switch), stringResource(R.string.signup_switch_action), onLogin)
    }
}

@Composable
private fun AuthLayout(title: String, subtitle: String, form: @Composable () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(CommerceSpace.xl),
            verticalArrangement = Arrangement.spacedBy(CommerceSpace.md),
        ) {
            Row(
                Modifier.padding(top = CommerceSpace.lg),
                Arrangement.spacedBy(CommerceSpace.md),
                Alignment.Bottom,
            ) {
                AuthImage("lamp_brass", 150)
                AuthImage("chair_sage", 190)
                AuthImage("vase_terracotta", 130)
            }
            Text(title, Modifier.padding(top = CommerceSpace.xl), style = CommerceType.display)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = CommerceType.body)
            form()
            Text(
                stringResource(R.string.fixture_note),
                Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = CommerceType.label,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun RowScope.AuthImage(imageKey: String, height: Int) =
    ProductImage(imageKey, Modifier.weight(1f).height(height.dp), shape = MaterialTheme.shapes.large)

@Composable
private fun SubmitButton(text: String, phase: ScreenPhase, enabled: Boolean, onClick: () -> Unit) {
    (phase as? ScreenPhase.Failed)?.let {
        Text(errorText(it.error), color = MaterialTheme.colorScheme.error, style = CommerceType.bodySmall)
    }
    PrimaryButton(
        text,
        onClick,
        Modifier.fillMaxWidth().padding(top = CommerceSpace.sm),
        enabled = enabled,
        loading = phase == ScreenPhase.Loading,
    )
}

@Composable
private fun SwitchPrompt(question: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), Arrangement.Center, Alignment.CenterVertically) {
        Text(question, color = MaterialTheme.colorScheme.onSurfaceVariant, style = CommerceType.bodySmall)
        TextButton(onClick) { Text(action, style = CommerceType.bodySmallStrong) }
    }
}

private fun FieldStatus.errorCode(): String? = (this as? FieldStatus.Invalid)?.code
