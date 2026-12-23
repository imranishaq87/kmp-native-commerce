package dev.imranishaq.commerce.feature.auth.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CredentialRulesTest {
    @Test
    fun `invalid email and short password return field codes`() {
        assertEquals("email.invalid", emailError("not-an-email"))
        assertEquals("password.tooShort", passwordError("short"))
        assertNull(emailError("shopper@example.com"))
        assertNull(passwordError("longenough"))
    }
}
