package dev.imranishaq.commerce.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class MoneyTest {
    @Test
    fun `minor units add in one currency`() {
        val total = Money(1999, "USD") + Money(500, "USD")
        assertEquals(2499, total.minor)
    }

    @Test
    fun `mixed currencies fail`() {
        assertFailsWith<IllegalArgumentException> {
            Money(100, "USD") + Money(100, "EUR")
        }
    }

    @Test
    fun `unknown currency is rejected`() {
        assertNull(moneyOrNull(100, "ZZZ"))
        assertNull(moneyOrNull(-1, "USD"))
    }
}
