package dev.imranishaq.commerce.feature.orders.domain

import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.feature.orders.api.OrdersRepository

class LoadOrdersUseCase(private val repository: OrdersRepository) {
    suspend operator fun invoke() = repository.orders()
}

class LoadOrderUseCase(private val repository: OrdersRepository) {
    suspend operator fun invoke(id: OrderId) = repository.order(id)
}
