package br.com.challenge.fase5.automotors.core.port.`in`.order

import br.com.challenge.fase5.automotors.core.domain.order.Order

interface ReserveOrderUseCase {
    fun reserve(orderId: Long, holdMinutes: Long = 15): Order
}