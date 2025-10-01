package br.com.challenge.fase5.automotors.adapters.out.persistence.order

import br.com.challenge.fase5.automotors.core.domain.order.OrderStatus
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "orders")
data class OrderEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val customerId: Long,

    @Column(nullable = false)
    val vehicleId: Long,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val status: OrderStatus = OrderStatus.CREATED,

    @Column(nullable = false)
    val totalAmount: BigDecimal,

    val preferenceId: String? = null,
    var paymentCode: String? = null,
    val externalRef: String? = null,
    val reservedUntil: Instant? = null,
    val paidAt: Instant? = null,

    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)
