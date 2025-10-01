package br.com.challenge.fase5.automotors.core.port.`in`.order

import br.com.challenge.fase5.automotors.adapters.`in`.order.dto.PayResponse
import br.com.challenge.fase5.automotors.core.domain.order.Order

interface StartPaymentUseCase {
    fun startPayment(orderId: Long): PayResponse
}