// OrderController.kt
package br.com.challenge.fase5.automotors.adapters.`in`.order

import br.com.challenge.fase5.automotors.adapters.`in`.order.dto.*
import br.com.challenge.fase5.automotors.adapters.out.persistence.order.OrderMapper.toResponse
import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.dto.CardPaymentRequest
import br.com.challenge.fase5.automotors.adapters.out.persistence.payment.dto.PaymentStartResponse
import br.com.challenge.fase5.automotors.core.domain.order.Order
import br.com.challenge.fase5.automotors.core.port.`in`.order.CancelOrderUseCase
import br.com.challenge.fase5.automotors.core.port.`in`.order.CreateOrderUseCase
import br.com.challenge.fase5.automotors.core.port.`in`.order.GetOrderUseCase
import br.com.challenge.fase5.automotors.core.port.`in`.order.PickupOrderUseCase
import br.com.challenge.fase5.automotors.core.port.`in`.order.ReserveOrderUseCase
import br.com.challenge.fase5.automotors.core.port.`in`.order.StartPaymentUseCase
import br.com.challenge.fase5.automotors.core.port.`in`.payment.PaymentUseCase
import br.com.challenge.fase5.automotors.core.port.out.order.OrderRepositoryPort
import br.com.challenge.fase5.automotors.core.usecase.payment.MercadoPagoService
import jakarta.validation.Valid
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/orders")
class OrderController(
    private val createUC: CreateOrderUseCase,
    private val reserveUC: ReserveOrderUseCase,
    private val payUC: StartPaymentUseCase,
    private val pickupUC: PickupOrderUseCase,
    private val cancelUC: CancelOrderUseCase,
    private val orderRepo: OrderRepositoryPort,
    private val paymentUC: PaymentUseCase,
    @Value("\${PUBLIC_BASE_URL:http://localhost:8080}") private var publicBaseUrl: String
) {
    @PostMapping
    fun create(@RequestBody @Valid req: CreateOrderRequest): OrderResponse =
        createUC.create(req.customerId, req.vehicleId).toResponse()

    @PutMapping("/{id}/reserve")
    fun reserve(@PathVariable id: Long, @RequestBody(required = false) req: ReserveRequest?): OrderResponse =
        reserveUC.reserve(id, req?.holdMinutes ?: 15).toResponse()

    @PutMapping("/{id}/pay")
    fun startPayment(@PathVariable id: Long): PayResponse =
        payUC.startPayment(id)

    @PutMapping("/{id}/pickup")
    fun pickup(@PathVariable id: Long): OrderResponse =
        pickupUC.pickup(id).toResponse()

    @PutMapping("/{id}/cancel")
    fun cancel(@PathVariable id: Long): OrderResponse =
        cancelUC.cancel(id).toResponse()

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): OrderResponse =
        orderRepo.findById(id).toResponse()

    @PutMapping("/{id}/sync-payment")
    fun syncPayment(@PathVariable id: Long): PayResponse {
        val info = paymentUC.syncPayment(id) // injete MercadoPagoService no controller
        return PayResponse(
            paymentId = info.paymentId,
            status = info.status,
            externalRef = info.externalReference,
            qrCode = info.qrCode,
            qrCodeBase64 = info.qrCodeBase64
        )
    }

    @PostMapping("/{id}/pay-card")
    fun payWithCard(
        @PathVariable id: Long,
        @RequestBody @Valid body: CardPaymentRequest
    ): ResponseEntity<PaymentStartResponse> {
        val res = paymentUC.startCard(
            orderId = id,
            req = body,
            baseUrl = publicBaseUrl,
        )
        return ResponseEntity.ok(res)
    }

}

