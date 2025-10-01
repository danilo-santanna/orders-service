package br.com.challenge.fase5.automotors.adapters.`in`.payment

import br.com.challenge.fase5.automotors.core.port.`in`.payment.HandlePaymentWebhookUseCase
import br.com.challenge.fase5.automotors.core.port.out.payment.PaymentGatewayPort
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/payments")
class PaymentWebhookController(
    private val gateway: PaymentGatewayPort,
    private val handler: HandlePaymentWebhookUseCase,
    @Value("\${MP_WEBHOOK_SECRET:}") private val secret: String
) {

    data class WebhookBody(val type: String?, val data: Map<String, Any>?)

    @PostMapping("/webhook")
    fun webhook(
        @RequestHeader(name = "x-signature", required = false) signature: String?,
        @RequestBody body: WebhookBody
    ): ResponseEntity<Void> {

        if (body.type != "payment") return ResponseEntity.ok().build()

        val paymentId = body.data?.get("id")?.toString()?.toLongOrNull() ?: return ResponseEntity.ok().build()
        val p = gateway.getPayment(paymentId)
        if (p.status == "approved") {
            p.externalReference?.let { handler.handlePaymentApproved(it, paymentId) }
        }
        return ResponseEntity.ok().build()
    }
}
