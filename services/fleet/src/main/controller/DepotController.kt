package com.aifleet.fleet.controller

import com.aifleet.fleet.domain.Depot
import com.aifleet.fleet.service.DepotService
import jakarta.validation.Valid
import jakarta.validation.constraints.*
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

data class CreateDepotRequest(
    @field:NotBlank
    val fleetId: String,

    @field:NotBlank
    @field:Size(max = 150)
    val name: String,

    @field:DecimalMin("-90.0")
    @field:DecimalMax("90.0")
    val latitude: BigDecimal,

    @field:DecimalMin("-180.0")
    @field:DecimalMax("180.0")
    val longitude: BigDecimal,

    @field:DecimalMin("0.001")
    val maxGridPowerKw: BigDecimal,

    @field:Min(1)
    val parkingCapacity: Int,
)

@RestController
@RequestMapping("/api/v1/depots")
class DepotController(
    private val service: DepotService,
) {

    @GetMapping
    fun list(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @RequestParam(required = false) fleetId: String?,
    ): List<Depot> =
        service.list(tenantId, fleetId)

    @GetMapping("/{id}")
    fun get(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @PathVariable id: String,
    ): Depot =
        service.get(tenantId, id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @Valid @RequestBody request: CreateDepotRequest,
    ): Depot =
        service.create(
            tenantId = tenantId,
            fleetId = request.fleetId,
            name = request.name,
            latitude = request.latitude,
            longitude = request.longitude,
            maxGridPowerKw = request.maxGridPowerKw,
            parkingCapacity = request.parkingCapacity,
        )
}