package br.com.challenge.fase5.automotors.adapters.`in`.order.dto

import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class CreateOrderRequest(
    @field:NotNull val customerId: Long,
    @field:NotNull val vehicleId: Long
)
