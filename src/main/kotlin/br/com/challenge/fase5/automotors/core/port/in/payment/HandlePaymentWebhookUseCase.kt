package br.com.challenge.fase5.automotors.core.port.`in`.payment

interface HandlePaymentWebhookUseCase {
    fun handlePaymentApproved(externalRef: String, paymentId: Long)
}
