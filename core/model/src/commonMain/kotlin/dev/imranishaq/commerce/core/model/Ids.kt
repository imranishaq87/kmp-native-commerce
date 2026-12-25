package dev.imranishaq.commerce.core.model

import kotlin.jvm.JvmInline

@JvmInline
value class ProductId(val value: String)

/** The exact thing a shopper buys: one product in one combination of its options. */
@JvmInline
value class VariantId(val value: String)

@JvmInline
value class OrderId(val value: String)

@JvmInline
value class UserId(val value: String)

@JvmInline
value class CartId(val value: String)
