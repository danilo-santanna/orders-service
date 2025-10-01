package br.com.challenge.fase5.automotors.adapters.`in`.order.dto

import jakarta.validation.constraints.Min

data class ReserveRequest(
    @field:Min(1) val holdMinutes: Long = 15
)