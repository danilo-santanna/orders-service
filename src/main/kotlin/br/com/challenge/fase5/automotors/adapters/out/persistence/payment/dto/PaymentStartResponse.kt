package br.com.challenge.fase5.automotors.adapters.out.persistence.payment.dto

import java.math.BigDecimal
import java.time.Instant

data class PaymentStartResponse(
    val paymentId: Long?,
    val status: String,
    val externalRef: String,
    val qrCode: String? = null,
    val qrCodeBase64: String? = null,
    val initPoint: String? = null
)

