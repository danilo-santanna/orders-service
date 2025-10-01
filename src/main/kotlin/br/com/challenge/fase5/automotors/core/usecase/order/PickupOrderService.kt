package br.com.challenge.fase5.automotors.core.usecase.order

import br.com.challenge.fase5.automotors.core.domain.order.Order
import br.com.challenge.fase5.automotors.core.domain.order.OrderStatus
import br.com.challenge.fase5.automotors.core.port.`in`.order.PickupOrderUseCase
import br.com.challenge.fase5.automotors.core.port.out.order.OrderRepositoryPort
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class PickupOrderService(
    private val repo: OrderRepositoryPort
) : PickupOrderUseCase {
    override fun pickup(orderId: Long): Order {
        val order = repo.findById(orderId)
        require(order.status == OrderStatus.PAID) { "Only PAID orders can be picked up" }
        order.status = OrderStatus.PICKED_UP
        order.pickedUpAt = Instant.now()
        return repo.save(order)
    }
}
