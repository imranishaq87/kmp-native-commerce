package dev.imranishaq.commerce.feature.checkout.domain

import dev.imranishaq.commerce.feature.checkout.api.CheckoutRepository
import dev.imranishaq.commerce.feature.checkout.model.CheckoutDraft
import dev.imranishaq.commerce.feature.checkout.model.CheckoutSummary

enum class CheckoutField(internal val minLength: Int, internal val errorCode: String) {
    Name(2, "name.tooShort"),
    Street(5, "street.tooShort"),
    City(2, "city.tooShort"),
    PostalCode(3, "postalCode.tooShort"),
}

fun checkoutFieldError(field: CheckoutField, value: String): String? =
    if (value.trim().length >= field.minLength) null else field.errorCode

class LoadCheckoutSummaryUseCase(private val repository: CheckoutRepository) {
    suspend operator fun invoke() = repository.summary()
}

class CheckCheckoutStockUseCase(private val repository: CheckoutRepository) {
    suspend operator fun invoke(summary: CheckoutSummary) = repository.checkStock(summary)
}

/** Keeps the unfinished form while the shopper goes back to the cart. */
class CheckoutDraftUseCase(private val repository: CheckoutRepository) {
    operator fun invoke(): CheckoutDraft? = repository.rememberedDraft()

    fun remember(draft: CheckoutDraft) = repository.rememberDraft(draft)

    fun forget() = repository.rememberDraft(null)
}

class PlaceOrderUseCase(private val repository: CheckoutRepository) {
    suspend operator fun invoke(draft: CheckoutDraft) = repository.placeOrder(draft)
}
