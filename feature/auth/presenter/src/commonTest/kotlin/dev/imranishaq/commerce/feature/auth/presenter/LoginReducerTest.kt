package dev.imranishaq.commerce.feature.auth.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LoginReducerTest {
    @Test
    fun `invalid submit returns field codes and no command`() {
        val result = loginReducer.reduce(
            LoginState(email = "bad", password = "short"),
            LoginIntent.Submit,
        )
        assertEquals(FieldStatus.Invalid("email.invalid"), result.state.emailStatus)
        assertEquals(FieldStatus.Invalid("password.tooShort"), result.state.passwordStatus)
        assertTrue(result.commands.isEmpty())
    }

    @Test
    fun `second submit while loading emits no command`() {
        val loading = LoginState(
            email = "shopper@example.com",
            password = "longenough",
            phase = ScreenPhase.Loading,
        )
        val result = loginReducer.reduce(loading, LoginIntent.Submit)
        assertTrue(result.commands.isEmpty())
        assertEquals(ScreenPhase.Loading, result.state.phase)
    }

    @Test
    fun `a failed sign in can be retried without editing a field`() {
        val loading = LoginState("shopper@example.com", "longenough", phase = ScreenPhase.Loading)
        val failed = loginReducer.reduce(loading, LoginIntent.Failed(AppError.Offline)).state
        assertTrue(failed.canSubmit)
        assertEquals(1, loginReducer.reduce(failed, LoginIntent.Submit).commands.size)
    }
}
