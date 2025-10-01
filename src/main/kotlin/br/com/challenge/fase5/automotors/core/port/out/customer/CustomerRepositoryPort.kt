package br.com.challenge.fase5.automotors.core.port.out.customer

import br.com.challenge.fase5.automotors.core.domain.customer.Customer
import java.util.Optional

interface CustomerRepositoryPort {
    fun save(c: Customer): Customer
    fun findById(id: Long): Customer
    fun deleteById(id: Long)
    fun existsByEmail(email: String): Boolean
    fun existsByCpf(cpf: String): Boolean
}
