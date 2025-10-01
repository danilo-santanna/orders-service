package br.com.challenge.fase5.automotors.adapters.out.http.vehicle

import br.com.challenge.fase5.automotors.core.domain.vehicle.Vehicle
import br.com.challenge.fase5.automotors.core.domain.vehicle.VehicleStatus
import br.com.challenge.fase5.automotors.core.port.out.vehicle.VehicleRepositoryPort
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate

@Component
class VehicleHttpAdapter(
    @Value("\${VEHICLES_BASE_URL:http://localhost:8082}") private val baseUrl: String
) : VehicleRepositoryPort {

    private val rest = RestTemplate()

    override fun save(vehicle: Vehicle): Vehicle {
        val url = "$baseUrl/internal/vehicles/${vehicle.id}"
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        val entity: HttpEntity<Vehicle> = HttpEntity(vehicle, headers)
        return rest.postForObject(url, entity, Vehicle::class.java)!!
    }

    override fun findById(id: Long): Vehicle =
        rest.getForObject("$baseUrl/internal/vehicles/$id", Vehicle::class.java)!!

    override fun findAll(): List<Vehicle> =
        rest.getForEntity("$baseUrl/internal/vehicles", Array<Vehicle>::class.java).body?.toList() ?: emptyList()

    override fun deleteById(id: Long) {
        rest.delete("$baseUrl/internal/vehicles/$id")
    }

    override fun findByStatus(status: VehicleStatus): List<Vehicle> =
        rest.getForEntity("$baseUrl/internal/vehicles/status/${status.name}", Array<Vehicle>::class.java).body?.toList() ?: emptyList()
}
