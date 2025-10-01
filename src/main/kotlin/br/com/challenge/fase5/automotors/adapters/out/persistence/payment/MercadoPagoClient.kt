package br.com.challenge.fase5.automotors.adapters.out.persistence.payment

import br.com.challenge.fase5.automotors.adapters.`in`.web.PaymentGatewayException
import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.dto.CardPaymentRequest
import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.model.PixPaymentInfo
import br.com.challenge.fase5.automotors.core.port.out.payment.PaymentGatewayPort
import com.mercadopago.MercadoPagoConfig
import com.mercadopago.client.payment.PaymentClient
import com.mercadopago.client.payment.PaymentCreateRequest
import com.mercadopago.client.payment.PaymentPayerRequest
import com.mercadopago.core.MPRequestOptions
import com.mercadopago.exceptions.MPApiException
import com.mercadopago.exceptions.MPException
import com.mercadopago.resources.payment.Payment
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.math.BigDecimal

@Component
class MercadoPagoClient(
    @Value("\${MP_ACCESS_TOKEN:TEST-7798263822723552-091421-4532a81a235a434cd9ca82b709e053ba-791490690}") accessToken: String,
    @Value("\${PUBLIC_BASE_URL:http://localhost:8080}") private var notificationUrl: String
) : PaymentGatewayPort {
    private val log = LoggerFactory.getLogger(javaClass)
    private val client = PaymentClient()

    init {
        require(accessToken.isNotBlank()) { "Missing MP_ACCESS_TOKEN" }
        MercadoPagoConfig.setAccessToken(accessToken)
        log.info("[MP] SDK configured. token startsWith={}", accessToken.take(4))
        notificationUrl += "/payments/webhook"
        log.info("[MP] notificationUrl={}", notificationUrl)


    }

    override fun createPixPayment(
        amount: BigDecimal,
        externalReference: String,
        payerEmail: String?
    ): Payment {
        val email = payerEmail?.takeIf { it.isNotBlank() } ?: "buyer.test@example.com"

        val req = PaymentCreateRequest.builder()
            .transactionAmount(amount)
            .paymentMethodId("pix")
            .externalReference(externalReference)
            .payer(PaymentPayerRequest.builder().email(email).build())
            .description("PIX payment for $externalReference")
            .notificationUrl(notificationUrl)
            .build()

        return try {
            client.create(req)
        } catch (e: MPApiException) {
            log.error("[MP] API error status={}, content={}", e.statusCode, e.apiResponse.content)
            throw PaymentGatewayException("Mercado Pago error ${e.statusCode}: ${e.apiResponse.content}")
        } catch (e: MPException) {
            log.error("[MP] SDK error: {}", e.message, e)
            throw PaymentGatewayException("Mercado Pago SDK error: ${e.message}")
        }
    }

    override fun createCardPayment(
        amount: BigDecimal,
        externalReference: String,
        req: CardPaymentRequest,
        notificationUrl: String?,
        idempotencyKey: String?
    ): Payment {
        val payer = PaymentPayerRequest.builder()
            .email(req.payerEmail)
            .identification(
                req.identificationType?.let { type ->
                    req.identificationNumber?.let { num ->
                        com.mercadopago.client.common.IdentificationRequest.builder()
                            .type(type).number(num).build()
                    }
                }
            )
            .build()

        val builder = PaymentCreateRequest.builder()
            .transactionAmount(amount)
            .token(req.token)
            .paymentMethodId(req.paymentMethodId)
            .installments(req.installments)
            .payer(payer)
            .description("Card payment for $externalReference")
            .externalReference(externalReference)

        if (!notificationUrl.isNullOrBlank()) {
            builder.notificationUrl(notificationUrl)
        }

        val request = builder.build()

        return try {
            if (idempotencyKey.isNullOrBlank()) {
                client.create(request)
            } else {
                val opts = MPRequestOptions
                    .builder()
                    .customHeaders(mapOf<String, String>("X-Idempotency-Key" to idempotencyKey)).build()
                client.create(request, opts)
            }
        } catch (e: MPApiException) {
            log.error("[MP] API error status={}, content={}", e.statusCode, e.apiResponse.content)
            throw PaymentGatewayException("Mercado Pago error ${e.statusCode}: ${e.apiResponse.content}")
        } catch (e: MPException) {
            log.error("[MP] SDK error: {}", e.message, e)
            throw PaymentGatewayException("Mercado Pago SDK error: ${e.message}")
        }
    }


    override fun getPayment(id: Long): Payment = try {
        client.get(id)
    } catch (e: MPApiException) {
        log.error("[MP] API error status={}, content={}", e.statusCode, e.apiResponse.content)
        throw PaymentGatewayException("Mercado Pago error ${e.statusCode}: ${e.apiResponse.content}")
    }

    /** Extracts PIX info (qr_code & qr_code_base64) from a Payment resource. */
    override fun toPixInfo(p: Payment): PixPaymentInfo {
        val poi = p.pointOfInteraction
        val tx = poi?.transactionData
        return PixPaymentInfo(
            paymentId = p.id,
            status = p.status,
            externalReference = p.externalReference,
            qrCode = tx?.qrCode,
            qrCodeBase64 = tx?.qrCodeBase64
        )
    }
}

@RestControllerAdvice
class PaymentExceptionHandler {
    data class ApiError(val message: String)

    @ExceptionHandler(PaymentGatewayException::class)
    fun handle(e: PaymentGatewayException) =
        ResponseEntity.status(502).body(ApiError(e.message ?: "Payment gateway error"))

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArg(e: IllegalArgumentException) =
        ResponseEntity.badRequest().body(ApiError(e.message ?: "Bad request"))
}
