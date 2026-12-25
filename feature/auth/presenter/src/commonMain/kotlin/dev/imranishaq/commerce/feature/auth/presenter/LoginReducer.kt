package dev.imranishaq.commerce.feature.auth.presenter

import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.auth.domain.emailError
import dev.imranishaq.commerce.feature.auth.domain.passwordError

internal val loginReducer = Reducer<LoginState, LoginIntent, LoginCommand, LoginEffect> { state, intent ->
    when (intent) {
        is LoginIntent.EmailChanged -> {
            val status = field(emailError(intent.value), intent.value)
            val next = state.copy(email = intent.value, emailStatus = status)
            ReduceResult(next.copy(canSubmit = canSubmit(next)))
        }
        is LoginIntent.PasswordChanged -> {
            val status = field(passwordError(intent.value), intent.value)
            val next = state.copy(password = intent.value, passwordStatus = status)
            ReduceResult(next.copy(canSubmit = canSubmit(next)))
        }
        LoginIntent.Submit -> submit(state)
        LoginIntent.Succeeded -> ReduceResult(
            state = state.copy(phase = ScreenPhase.Content, password = ""),
            effects = listOf(LoginEffect.SignedIn),
        )
        is LoginIntent.Failed -> ReduceResult(state.copy(phase = ScreenPhase.Failed(intent.error), canSubmit = true))
    }
}

private fun submit(state: LoginState): ReduceResult<LoginState, LoginCommand, LoginEffect> {
    if (state.phase == ScreenPhase.Loading) return ReduceResult(state)
    val emailCode = emailError(state.email)
    val passwordCode = passwordError(state.password)
    if (emailCode != null || passwordCode != null) {
        return ReduceResult(
            state.copy(
                emailStatus = emailCode?.let { FieldStatus.Invalid(it) } ?: FieldStatus.Valid,
                passwordStatus = passwordCode?.let { FieldStatus.Invalid(it) } ?: FieldStatus.Valid,
                canSubmit = false,
            ),
        )
    }
    return ReduceResult(
        state = state.copy(phase = ScreenPhase.Loading, canSubmit = false),
        commands = listOf(LoginCommand.Submit(state.email, state.password)),
    )
}

private fun field(code: String?, value: String): FieldStatus = when {
    value.isEmpty() -> FieldStatus.Untouched
    code != null -> FieldStatus.Invalid(code)
    else -> FieldStatus.Valid
}

private fun canSubmit(state: LoginState): Boolean =
    state.phase != ScreenPhase.Loading &&
        emailError(state.email) == null &&
        passwordError(state.password) == null
