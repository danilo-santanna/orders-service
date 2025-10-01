package br.com.challenge.fase5.automotors.adapters.out.persistence.order

import br.com.challenge.fase5.automotors.core.domain.order.Order
import br.com.challenge.fase5.automotors.core.port.out.order.OrderRepositoryPort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Component

@Component
class OrderJpaAdapter(
    private val repo: OrderJpaRepository,
    private val mapper: OrderMapper
) : OrderRepositoryPort {

    override fun save(order: Order): Order {
        val entity = OrderMapper.toEntity(order)
        return OrderMapper.toDomain(repo.save(entity))
    }

    override fun findById(id: Long): Order =
        repo.findByIdOrNull(id)?.let { mapper.toDomain(it) }
            ?: throw NoSuchElementException("Order $id not found")

    override fun deleteById(id: Long) = repo.deleteById(id)
}
