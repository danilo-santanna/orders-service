package br.com.challenge.fase5.automotors.adapters.out.http.customer

import br.com.challenge.fase5.automotors.core.domain.customer.Customer
import br.com.challenge.fase5.automotors.core.port.out.customer.CustomerRepositoryPort
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate

@Component
class CustomerHttpAdapter(
    @Value("\${CUSTOMERS_BASE_URL:http://localhost:8081}") private val baseUrl: String
) : CustomerRepositoryPort {

    private val rest = RestTemplate()

    override fun save(c: Customer): Customer =
        rest.postForObject("$baseUrl/internal/customers", c, Customer::class.java)!!

    override fun findById(id: Long): Customer =
        rest.getForObject("$baseUrl/customers/$id", Customer::class.java)!!

    override fun deleteById(id: Long) {
        rest.delete("$baseUrl/internal/customers/$id")
    }

    override fun existsByEmail(email: String): Boolean {
        return try {
            val arr = rest.getForEntity("$baseUrl/customers", Array<Customer>::class.java).body ?: emptyArray()
            arr.any { it.email.equals(email, ignoreCase = true) }
        } catch (_: Exception) {
            false
        }
    }

    override fun existsByCpf(cpf: String): Boolean {
        return try {
            val arr = rest.getForEntity("$baseUrl/customers", Array<Customer>::class.java).body ?: emptyArray()
            arr.any { it.cpf == cpf }
        } catch (_: Exception) {
            false
        }
    }
}
