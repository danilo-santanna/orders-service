package br.com.challenge.fase5.automotors.adapters.out.persistence.payment.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive

data class CardPaymentRequest(
    @field:NotBlank
    val token: String,

    @field:NotBlank
    val paymentMethodId: String, // ex: "visa"

    val issuerId: String? = null,

    @field:Positive
    val installments: Int = 1,

    @field:NotBlank @field:Email
    val payerEmail: String,

    @field:NotBlank
    val identificationType: String, // ex: "CPF"

    @field:NotBlank
    val identificationNumber: String // ex: "19119119100"
)
