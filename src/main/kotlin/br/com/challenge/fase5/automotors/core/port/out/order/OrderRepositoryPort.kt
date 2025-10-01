package br.com.challenge.fase5.automotors.core.port.out.order

import br.com.challenge.fase5.automotors.core.domain.order.Order
import java.util.*

interface OrderRepositoryPort {
    fun save(order: Order): Order
    fun findById(id: Long): Order
    fun deleteById(id: Long)
}
