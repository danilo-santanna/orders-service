package br.com.challenge.fase5.automotors.core.port.`in`.order

import br.com.challenge.fase5.automotors.core.domain.order.Order

interface CreateOrderUseCase {
    fun create(customerId: Long, vehicleId: Long): Order
}