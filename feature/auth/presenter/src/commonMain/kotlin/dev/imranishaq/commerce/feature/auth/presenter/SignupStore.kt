package dev.imranishaq.commerce.feature.auth.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.auth.api.AuthResult
import dev.imranishaq.commerce.feature.auth.domain.SignupUseCase
import dev.imranishaq.commerce.feature.auth.domain.emailError
import dev.imranishaq.commerce.feature.auth.domain.nameError
import dev.imranishaq.commerce.feature.auth.domain.passwordError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class SignupState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val nameStatus: FieldStatus = FieldStatus.Untouched,
    val emailStatus: FieldStatus = FieldStatus.Untouched,
    val passwordStatus: FieldStatus = FieldStatus.Untouched,
    val phase: ScreenPhase = ScreenPhase.Idle,
    val canSubmit: Boolean = false,
)

sealed interface SignupIntent {
    data class NameChanged(val value: String) : SignupIntent
    data class EmailChanged(val value: String) : SignupIntent
    data class PasswordChanged(val value: String) : SignupIntent
    data object Submit : SignupIntent
    data object Succeeded : SignupIntent
    data class Failed(val error: AppError) : SignupIntent
}

sealed interface SignupEffect {
    data object SignedIn : SignupEffect
}

internal sealed interface SignupCommand {
    data class Submit(val name: String, val email: String, val password: String) : SignupCommand
}

internal val signupReducer = Reducer<SignupState, SignupIntent, SignupCommand, SignupEffect> { state, intent ->
    when (intent) {
        is SignupIntent.NameChanged -> ReduceResult(state.copy(name = intent.value).validated())
        is SignupIntent.EmailChanged -> ReduceResult(state.copy(email = intent.value).validated())
        is SignupIntent.PasswordChanged -> ReduceResult(state.copy(password = intent.value).validated())
        SignupIntent.Submit -> submitSignup(state)
        SignupIntent.Succeeded -> ReduceResult(
            state.copy(phase = ScreenPhase.Content, password = ""),
            effects = listOf(SignupEffect.SignedIn),
        )
        is SignupIntent.Failed -> ReduceResult(state.copy(phase = ScreenPhase.Failed(intent.error), canSubmit = true))
    }
}

private fun SignupState.validated(): SignupState {
    val next = copy(
        nameStatus = status(nameError(name), name),
        emailStatus = status(emailError(email), email),
        passwordStatus = status(passwordError(password), password),
    )
    return next.copy(
        canSubmit = next.phase != ScreenPhase.Loading &&
            nameError(name) == null &&
            emailError(email) == null &&
            passwordError(password) == null,
    )
}

private fun submitSignup(state: SignupState): ReduceResult<SignupState, SignupCommand, SignupEffect> {
    if (state.phase == ScreenPhase.Loading) return ReduceResult(state)
    val checked = state.validated()
    if (!checked.canSubmit) return ReduceResult(checked.copy(canSubmit = false))
    return ReduceResult(
        state = checked.copy(phase = ScreenPhase.Loading, canSubmit = false),
        commands = listOf(SignupCommand.Submit(state.name, state.email, state.password)),
    )
}

private fun status(code: String?, value: String): FieldStatus = when {
    value.isEmpty() -> FieldStatus.Untouched
    code != null -> FieldStatus.Invalid(code)
    else -> FieldStatus.Valid
}

class SignupStore(
    signup: SignupUseCase,
) : Store<SignupState, SignupIntent, SignupEffect> {
    private val store = MviStore(
        initialState = SignupState(),
        reducer = signupReducer,
        commandHandler = { command, dispatch ->
            when (command) {
                is SignupCommand.Submit -> {
                    try {
                        when (val result = signup(command.name, command.email, command.password)) {
                            is AuthResult.Ok -> dispatch(SignupIntent.Succeeded)
                            is AuthResult.Err -> dispatch(SignupIntent.Failed(result.error))
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    }
                }
            }
        },
    )

    override val state: StateFlow<SignupState> = store.state
    override val effects: Flow<SignupEffect> = store.effects
    override fun dispatch(intent: SignupIntent) = store.dispatch(intent)
    override fun close() = store.close()
}
