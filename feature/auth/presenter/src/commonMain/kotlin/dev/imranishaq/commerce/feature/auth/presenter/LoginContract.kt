package dev.imranishaq.commerce.feature.auth.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.core.mvi.ScreenPhase

data class LoginState(
    val email: String = "",
    val password: String = "",
    val emailStatus: FieldStatus = FieldStatus.Untouched,
    val passwordStatus: FieldStatus = FieldStatus.Untouched,
    val phase: ScreenPhase = ScreenPhase.Idle,
    val canSubmit: Boolean = false,
)

sealed interface LoginIntent {
    data class EmailChanged(val value: String) : LoginIntent
    data class PasswordChanged(val value: String) : LoginIntent
    data object Submit : LoginIntent
    data object Succeeded : LoginIntent
    data class Failed(val error: AppError) : LoginIntent
}

sealed interface LoginEffect {
    data object SignedIn : LoginEffect
}

internal sealed interface LoginCommand {
    data class Submit(val email: String, val password: String) : LoginCommand
}
