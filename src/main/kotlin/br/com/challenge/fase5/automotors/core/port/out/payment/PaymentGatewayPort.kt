package br.com.challenge.fase5.automotors.core.port.out.payment

import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.dto.CardPaymentRequest
import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.model.PixPaymentInfo
import com.mercadopago.resources.payment.Payment
import java.math.BigDecimal

interface PaymentGatewayPort {
    fun createPixPayment(amount: BigDecimal, externalReference: String, payerEmail: String?): Payment
    fun createCardPayment(
        amount: BigDecimal,
        externalReference: String,
        req: CardPaymentRequest,
        notificationUrl: String? = null,
        idempotencyKey: String? = null
    ): Payment
    fun getPayment(id: Long): Payment
    fun toPixInfo(p: Payment): PixPaymentInfo
}
