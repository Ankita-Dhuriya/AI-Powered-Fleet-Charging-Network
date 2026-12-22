package com.aifleet.fleet.controller

import com.aifleet.fleet.domain.RouteRequirement
import com.aifleet.fleet.service.RouteRequirementService
import jakarta.validation.Valid
import jakarta.validation.constraints.*
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal
import java.time.Instant

data class CrpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63(
    @field:NotBlank
    val vehicleId: String,

    @field:NotBlank
    val routeId: String,

    val departureAt: Instant,
    val arrivalDeadline: Instant,

    @field:DecimalMin("0.0")
    @field:DecimalMax("100.0")
    val requiredSocPercent: BigDecimal,

    @field:DecimalMin("0.001")
    val estimatedEnergyKwh: BigDecimal,

    @field:Min(1)
    @field:Max(100)
    val priority: Int = 50,
)

@RestController
@RequestMapping("/api/v1/route-requirements")
class RouteRequirementController(
    private val service: RouteRequirementService,
) {

    @GetMapping("/vehicles/{vehicleId}")
    fun listForVehicle(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @PathVariable vehicleId: String,
    ): List<RouteRequirement> =
        service.forVehicle(tenantId, vehicleId)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @Valid @RequestBody request: CrpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63,
    ): RouteRequirement =
        service.create(
            tenantId = tenantId,
            vehicleId = request.vehicleId,
            routeId = request.routeId,
            departureAt = request.departureAt,
            arrivalDeadline = request.arrivalDeadline,
            requiredSocPercent = request.requiredSocPercent,
            estimatedEnergyKwh = request.estimatedEnergyKwh,
            priority = request.priority,
        )
}