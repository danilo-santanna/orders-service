package br.com.challenge.fase5.automotors.core.usecase.order

import br.com.challenge.fase5.automotors.core.port.out.vehicle.VehicleRepositoryPort
import br.com.challenge.fase5.automotors.core.domain.order.Order
import br.com.challenge.fase5.automotors.core.domain.order.OrderStatus
import br.com.challenge.fase5.automotors.core.domain.vehicle.VehicleStatus
import br.com.challenge.fase5.automotors.core.port.`in`.order.ReserveOrderUseCase
import br.com.challenge.fase5.automotors.core.port.out.order.OrderRepositoryPort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ReserveOrderService(
    private val orderRepo: OrderRepositoryPort,
    private val vehicleRepo: VehicleRepositoryPort
) : ReserveOrderUseCase {
    @Transactional
    override fun reserve(orderId: Long, holdMinutes: Long): Order {
        val order = orderRepo.findById(orderId)
        val vehicle = vehicleRepo.findById(order.vehicleId)

        if (vehicle.status != VehicleStatus.AVAILABLE) {
            throw IllegalStateException("Vehicle not available")
        }

        val now = java.time.Instant.now()

        val updatedVehicle = vehicle.copy(
            status = VehicleStatus.RESERVED,
            reservedByOrderId = orderId,
            reservedUntil = now.plusSeconds(holdMinutes * 60),
            updatedAt = now
        )
        vehicleRepo.save(updatedVehicle)

        val updatedOrder = order.copy(
            status = OrderStatus.RESERVED,
            reservedAt = now,
            reservedUntil = updatedVehicle.reservedUntil,
            updatedAt = now
        )
        return orderRepo.save(updatedOrder)
    }
}
