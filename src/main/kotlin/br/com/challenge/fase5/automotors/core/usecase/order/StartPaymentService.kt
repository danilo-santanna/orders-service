package br.com.challenge.fase5.automotors.core.usecase.order

import br.com.challenge.fase5.automotors.adapters.`in`.order.dto.PayResponse
import br.com.challenge.fase5.automotors.core.port.`in`.order.StartPaymentUseCase
import br.com.challenge.fase5.automotors.core.usecase.payment.MercadoPagoService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class StartPaymentService(
    private val mpService: MercadoPagoService
) : StartPaymentUseCase {

    @Transactional
    override fun startPayment(orderId: Long): PayResponse {
        // Start PIX and return QR code info
        val info = mpService.startPix(orderId)
        return PayResponse(
            paymentId = info.paymentId,
            status = info.status,
            externalRef = info.externalReference,
            qrCode = info.qrCode,
            qrCodeBase64 = info.qrCodeBase64
        )
    }
}
