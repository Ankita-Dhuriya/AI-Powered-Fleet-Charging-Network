package com.aifleet.fleet.controller

import com.aifleet.fleet.dto.*
import com.aifleet.fleet.mapper.FleetMapper
import com.aifleet.fleet.service.VehicleService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/vehicles")
class VehicleController(
    private val service: VehicleService,
    private val mapper: FleetMapper,
) {

    @GetMapping
    fun list(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @RequestParam(required = false) fleetId: String?,
    ): List<VehicleResponse> =
        service.list(tenantId, fleetId)
            .map(mapper::toVehicleResponse)

    @GetMapping("/{id}")
    fun get(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @PathVariable id: String,
    ): VehicleResponse =
        mapper.toVehicleResponse(
            service.get(tenantId, id),
        )

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @Valid @RequestBody request: CreateVehicleRequest,
    ): VehicleResponse =
        mapper.toVehicleResponse(
            service.create(tenantId, request),
        )

    @PatchMapping("/{id}")
    fun update(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @PathVariable id: String,
        @Valid @RequestBody request: UpdateVehicleRequest,
    ): VehicleResponse =
        mapper.toVehicleResponse(
            service.update(
                tenantId,
                id,
                request,
            ),
        )
}