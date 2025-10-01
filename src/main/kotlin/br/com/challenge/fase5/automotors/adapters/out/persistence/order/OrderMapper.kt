package br.com.challenge.fase5.automotors.adapters.out.persistence.order

import br.com.challenge.fase5.automotors.adapters.`in`.order.dto.OrderResponse
import br.com.challenge.fase5.automotors.core.domain.order.Order
import org.springframework.stereotype.Component

@Component
object OrderMapper {
    fun toDomain(e: OrderEntity) = Order(
        id = e.id!!,
        customerId = e.customerId,
        vehicleId = e.vehicleId,
        status = e.status,
        totalAmount = e.totalAmount,
        preferenceId = e.preferenceId,
        externalRef = e.externalRef,
        reservedUntil = e.reservedUntil,
        paidAt = e.paidAt,
        paymentCode = e.paymentCode,
        createdAt = e.createdAt,
        updatedAt = e.updatedAt
    )

    fun toEntity(d: Order) = OrderEntity(
        id = d.id,
        customerId = d.customerId,
        vehicleId = d.vehicleId,
        status = d.status,
        totalAmount = d.totalAmount,
        preferenceId = d.preferenceId,
        externalRef = d.externalRef,
        reservedUntil = d.reservedUntil,
        paidAt = d.paidAt,
        paymentCode = d.paymentCode
    )

    fun Order.toResponse() = OrderResponse(
        id = requireNotNull(id),
        customerId = customerId,
        vehicleId = vehicleId,
        status = status.name,
        totalAmount = totalAmount.toPlainString(),
        preferenceId = preferenceId,
        externalRef = externalRef,
        reservedUntil = reservedUntil,
        paidAt = paidAt
    )

}
