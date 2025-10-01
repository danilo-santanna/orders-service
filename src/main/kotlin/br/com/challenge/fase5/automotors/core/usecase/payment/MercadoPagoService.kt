package br.com.challenge.fase5.automotors.core.usecase.payment

import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.dto.CardPaymentRequest
import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.dto.PaymentStartResponse
import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.model.PixPaymentInfo
import br.com.challenge.fase5.automotors.core.domain.order.Order
import br.com.challenge.fase5.automotors.core.domain.order.OrderStatus
import br.com.challenge.fase5.automotors.core.domain.vehicle.VehicleStatus
import br.com.challenge.fase5.automotors.core.port.`in`.payment.PaymentUseCase
import br.com.challenge.fase5.automotors.core.port.out.customer.CustomerRepositoryPort
import br.com.challenge.fase5.automotors.core.port.out.order.OrderRepositoryPort
import br.com.challenge.fase5.automotors.core.port.out.payment.PaymentGatewayPort
import br.com.challenge.fase5.automotors.core.port.out.vehicle.VehicleRepositoryPort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant


@Service
class MercadoPagoService(
    private val orders: OrderRepositoryPort,
    private val vehicles: VehicleRepositoryPort,
    private val customers: CustomerRepositoryPort,
    private val gateway: PaymentGatewayPort
) : PaymentUseCase {

    /**
     * Starts a PIX payment for the given order.
     * Pre-conditions: Order must be RESERVED.
     */
    @Transactional
    override fun startPix(orderId: Long): PixPaymentInfo {
        val order: Order = orders.findById(orderId)
        require(order.status == OrderStatus.RESERVED) { "Order must be RESERVED before paying" }

        val customer = customers.findById(order.customerId)
        val externalRef = "order-${order.id}"

        // Create PIX payment in Mercado Pago
        val payment = gateway.createPixPayment(
            amount = order.totalAmount,
            externalReference = externalRef,
            payerEmail = customer.email
        )

        // Persist outbound info on our side
        val updatedOrder = order.copy(
            paymentCode = payment.id.toString(),
            externalRef = externalRef
        )
        orders.save(updatedOrder)

        return gateway.toPixInfo(payment)
    }

    /**
     * Syncs payment status from MP and, if approved, mark order as PAID.
     * Useful when you don't have webhook (e.g., no ngrok).
     */
    @Transactional
    override fun syncPayment(orderId: Long): PixPaymentInfo {
        val order = orders.findById(orderId)
        val paymentId = order.paymentCode?.toLongOrNull()
            ?: error("Order has no payment linked yet")

        val payment = gateway.getPayment(paymentId)

        if (payment.status == "approved" && order.status != OrderStatus.PAID) {
            val updatedOrder = order.copy(
                status = OrderStatus.PAID,
                paidAt = Instant.now()
            )
            orders.save(updatedOrder)
        }
        return gateway.toPixInfo(payment)
    }


    @Transactional
    override fun startCard(orderId: Long, req: CardPaymentRequest, baseUrl: String): PaymentStartResponse {
        val order = orders.findById(orderId)
        require(order.status == OrderStatus.RESERVED) { "Order must be RESERVED to pay" }

        val externalRef = "order-${order.id}"
        val notifyUrl = "${baseUrl.trimEnd('/')}/payments/webhook"
        val idempotencyKey = "order-$orderId-card"

        val payment = gateway.createCardPayment(
            amount = order.totalAmount,
            externalReference = externalRef,
            req = req,
            notificationUrl = notifyUrl,
            idempotencyKey = idempotencyKey
        )

        val updatedOrder = order.copy(
            paymentCode = payment.id.toString(),
            externalRef = externalRef
        )
        orders.save(updatedOrder)

        if (payment.status?.equals("approved", ignoreCase = true) == true) {
            finalizeSale(order)
        }

        return PaymentStartResponse(
            paymentId = payment.id,
            status = payment.status ?: "unknown",
            externalRef = externalRef
        )
    }


    @Transactional
    private fun finalizeSale(order: Order) {
        // --- ORDER ---
        val updatedOrder = order.copy(
            status = OrderStatus.PAID,
            paidAt = Instant.now(),
            reservedUntil = null,
            updatedAt = Instant.now()
        )

        orders.save(updatedOrder)

        // --- VEHICLE ---
        val vehicle = vehicles.findById(order.vehicleId)

        val updatedVehicle = vehicle.copy(
            status = VehicleStatus.SOLD,
            reservedByOrderId = null,
            reservedUntil = null,
            updatedAt = Instant.now()
        )

        vehicles.save(updatedVehicle)
    }

}
