package dev.imranishaq.commerce.core.security

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SecureTokenStoreTest {
    @Test
    fun `fake store save read and clear match`() = runTest {
        val store = InMemorySecureTokenStore()
        store.save("mock.access.success", 3_600)
        val stored = store.read()
        assertEquals("mock.access.success", stored?.value)
        assertEquals(3_600, stored?.expiresAtEpochSeconds)
        store.clear()
        assertNull(store.read())
    }

    @Test
    fun `token operation log omits the raw token`() {
        val token = "mock.access.success"
        val message = tokenStoreEvent("token.save", tokenPresent = true)
        assertFalse(message.contains(token))
        assertTrue(message.contains("tokenPresent=true"))
        assertFalse(StoredToken(token, 10).toString().contains(token))
    }

    @Test
    fun `expiry comparison becomes expired`() {
        val token = StoredToken("mock.access.success", expiresAtEpochSeconds = 100)
        assertEquals(SessionState.Anonymous, SessionPolicy.fromToken(null, nowEpochSeconds = 50))
        assertEquals(
            SessionState.Authenticated(100),
            SessionPolicy.fromToken(token, nowEpochSeconds = 99),
        )
        assertEquals(SessionState.Expired, SessionPolicy.fromToken(token, nowEpochSeconds = 100))
    }

    @Test
    fun `controller starts restoring and restore without a token becomes anonymous`() = runTest {
        val controller = SessionController(InMemorySecureTokenStore()) { 50 }
        assertEquals(SessionState.Restoring, controller.state.value)
        controller.restore()
        assertEquals(SessionState.Anonymous, controller.state.value)
    }

    @Test
    fun `restore with a valid token becomes authenticated`() = runTest {
        val store = InMemorySecureTokenStore()
        store.save("mock.access.success", 100)
        val controller = SessionController(store) { 50 }
        controller.restore()
        assertEquals(SessionState.Authenticated(100), controller.state.value)
    }

    @Test
    fun `unauthorized clears the store`() = runTest {
        val store = InMemorySecureTokenStore()
        store.save("mock.access.success", 3_600)
        SessionPolicy.onUnauthorized(store)
        assertNull(store.read())
    }
}
