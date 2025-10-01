package br.com.challenge.fase5.automotors.adapters.out.persistence.payment.model

data class PixPaymentInfo(
    val paymentId: Long,
    val status: String?,            // e.g., pending, approved, rejected
    val externalReference: String?, // "order-<id>"
    val qrCode: String?,            // copy-and-paste string
    val qrCodeBase64: String?       // base64 image (data:image/png;base64,...)
)
