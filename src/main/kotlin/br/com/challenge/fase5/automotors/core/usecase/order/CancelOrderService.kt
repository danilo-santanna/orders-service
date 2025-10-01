package br.com.challenge.fase5.automotors.core.usecase.order

import br.com.challenge.fase5.automotors.core.domain.order.Order
import br.com.challenge.fase5.automotors.core.domain.order.OrderStatus
import br.com.challenge.fase5.automotors.core.port.`in`.order.CancelOrderUseCase
import br.com.challenge.fase5.automotors.core.port.out.order.OrderRepositoryPort
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class CancelOrderService(
    private val repo: OrderRepositoryPort
) : CancelOrderUseCase {
    override fun cancel(orderId: Long): Order {
        val order = repo.findById(orderId)
        require(order.status != OrderStatus.PAID) { "Paid orders cannot be canceled" }

        val updatedOrder = order.copy(
            status = OrderStatus.CANCELED,
            cancelledAt = Instant.now()
        )

        return repo.save(updatedOrder)
    }
}
