package br.com.challenge.fase5.automotors.core.usecase.payment

import br.com.challenge.fase5.automotors.core.domain.order.OrderStatus
import br.com.challenge.fase5.automotors.core.domain.vehicle.VehicleStatus
import br.com.challenge.fase5.automotors.core.port.`in`.payment.HandlePaymentWebhookUseCase
import br.com.challenge.fase5.automotors.core.port.out.order.OrderRepositoryPort
import br.com.challenge.fase5.automotors.core.port.out.vehicle.VehicleRepositoryPort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class HandlePaymentWebhookService(
    private val orders: OrderRepositoryPort,
    private val vehicles: VehicleRepositoryPort
) : HandlePaymentWebhookUseCase {

    @Transactional
    override fun handlePaymentApproved(externalRef: String, paymentId: Long) {
        val orderId = externalRef.removePrefix("order-").toLongOrNull()
            ?: return
        val order = orders.findById(orderId)
        if (order.status != OrderStatus.PAID) {
            val updated = order.copy(
                status = OrderStatus.PAID,
                paidAt = Instant.now(),
                externalRef = externalRef
            )
            orders.save(updated)

            val vehicle = vehicles.findById(order.vehicleId)
            val updatedVehicle = vehicle.copy(
                status = VehicleStatus.SOLD,
                reservedByOrderId = null,
                reservedUntil = null,
                updatedAt = Instant.now()
            )
            print("\nTESTE handlePaymentApproved updated vehicle: $updatedVehicle")
            vehicles.save(updatedVehicle)
        }
    }
}
