package br.com.challenge.fase5.automotors.core.usecase.order

import br.com.challenge.fase5.automotors.core.port.`in`.order.GetOrderUseCase
import br.com.challenge.fase5.automotors.core.port.out.order.OrderRepositoryPort
import org.springframework.stereotype.Service

@Service
class GetOrderService(
    private val repo: OrderRepositoryPort
) : GetOrderUseCase {
    override fun get(orderId: Long) = repo.findById(orderId)
}
