package br.com.challenge.fase5.automotors.core.port.`in`.payment

import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.dto.CardPaymentRequest
import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.dto.PaymentStartResponse
import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.model.PixPaymentInfo
import java.math.BigDecimal

interface PaymentUseCase {
    fun startPix(orderId: Long): PixPaymentInfo
    fun syncPayment(orderId: Long): PixPaymentInfo
    fun startCard(orderId: Long, req: CardPaymentRequest, baseUrl: String): PaymentStartResponse
}
