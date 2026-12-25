package dev.imranishaq.commerce.core.model

private val ISO_4217 = setOf("USD", "EUR", "GBP", "CAD")

data class Money(
    val minor: Long,
    val currency: String,
) {
    init {
        require(minor >= 0) { "Price minor units cannot be negative" }
        require(currency in ISO_4217) { "Unknown currency" }
    }

    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "Mixed currencies" }
        return Money(minor + other.minor, currency)
    }

    fun times(quantity: Int): Money = Money(minor * quantity, currency)
}

fun moneyOrNull(minor: Long, currency: String): Money? =
    if (minor < 0 || currency !in ISO_4217) null else Money(minor, currency)
