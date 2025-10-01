package br.com.challenge.fase5.automotors.adapters.`in`.order.dto

import java.math.BigDecimal
import java.time.Instant

data class OrderResponse(
    val id: Long,
    val customerId: Long,
    val vehicleId: Long,
    val status: String,
    val totalAmount: String,
    val preferenceId: String?,
    val externalRef: String?,
    val reservedUntil: Instant?,
    val paidAt: Instant?
)
