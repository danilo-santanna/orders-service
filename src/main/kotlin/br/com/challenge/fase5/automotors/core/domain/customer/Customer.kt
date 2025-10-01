package br.com.challenge.fase5.automotors.core.domain.customer

import java.time.Instant

data class Customer(
    val id: Long?,
    val name: String,
    val email: String,
    val cpf: String,
    val phone: String?,
    val createdAt: Instant?,
    val updatedAt: Instant?
)