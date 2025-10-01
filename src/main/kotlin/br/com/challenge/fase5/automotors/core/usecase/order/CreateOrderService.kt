package br.com.challenge.fase5.automotors.core.usecase.order

import br.com.challenge.fase5.automotors.core.domain.order.Order
import br.com.challenge.fase5.automotors.core.domain.order.OrderStatus
import br.com.challenge.fase5.automotors.core.domain.vehicle.VehicleStatus
import br.com.challenge.fase5.automotors.core.port.`in`.order.CreateOrderUseCase
import br.com.challenge.fase5.automotors.core.port.out.customer.CustomerRepositoryPort
import br.com.challenge.fase5.automotors.core.port.out.order.OrderRepositoryPort
import br.com.challenge.fase5.automotors.core.port.out.vehicle.VehicleRepositoryPort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.math.BigDecimal

@Service
class CreateOrderService(
    private val orderRepo:OrderRepositoryPort,
    private val vehicleRepo: VehicleRepositoryPort,
    private val customerRepo: CustomerRepositoryPort
) : CreateOrderUseCase {
    @Transactional
    override fun create(customerId: Long, vehicleId: Long): Order {
        // existence check
        customerRepo.findById(customerId)
        val vehicle = vehicleRepo.findById(vehicleId)
        if (vehicle.status != VehicleStatus.AVAILABLE) {
            throw IllegalStateException("Vehicle is not AVAILABLE")
        }
        return orderRepo.save(
            Order(
                customerId = customerId,
                vehicleId = vehicleId,
                totalAmount = vehicle.price
            )
        )
    }
}
