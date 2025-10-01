package br.com.challenge.fase5.automotors.adapters.`in`.order.dto

data class PayResponse(
    val paymentId: Long,
    val status: String?,
    val externalRef: String?,
    val qrCode: String?,
    val qrCodeBase64: String?
)