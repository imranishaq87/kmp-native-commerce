package dev.imranishaq.commerce.feature.auth.presenter

import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.auth.api.AuthResult
import dev.imranishaq.commerce.feature.auth.domain.LoginUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class LoginStore(
    login: LoginUseCase,
) : Store<LoginState, LoginIntent, LoginEffect> {
    private val store = MviStore(
        initialState = LoginState(),
        reducer = loginReducer,
        commandHandler = { command, dispatch ->
            when (command) {
                is LoginCommand.Submit -> {
                    try {
                        when (val result = login(command.email, command.password)) {
                            is AuthResult.Ok -> dispatch(LoginIntent.Succeeded)
                            is AuthResult.Err -> dispatch(LoginIntent.Failed(result.error))
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    }
                }
            }
        },
    )

    override val state: StateFlow<LoginState> = store.state
    override val effects: Flow<LoginEffect> = store.effects
    override fun dispatch(intent: LoginIntent) = store.dispatch(intent)
    override fun close() = store.close()
}
