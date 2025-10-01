package br.com.challenge.fase5.automotors.core.domain.order

import java.math.BigDecimal
import java.time.Instant

data class Order(
    var id: Long? = null,
    val customerId: Long,
    val vehicleId: Long,
    val status: OrderStatus = OrderStatus.CREATED,
    val totalAmount: BigDecimal,
    val preferenceId: String? = null,
    val paymentCode: String? = null,
    val externalRef: String? = null,
    val idempotencyKey: String? = null,
    val reservedAt: Instant? = null,
    val reservedUntil: Instant? = null,
    val paidAt: Instant? = null,
    val pickedUpAt: Instant? = null,
    val cancelledAt: Instant? = null,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
)