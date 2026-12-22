package com.aifleet.fleet.controller

import com.aifleet.fleet.domain.Fleet
import com.aifleet.fleet.dto.CreateFleetRequest
import com.aifleet.fleet.service.FleetService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/fleets")
class FleetController(
    private val service: FleetService,
) {

    @GetMapping
    fun list(
        @RequestHeader("X-Tenant-Id") tenantId: String,
    ): List<Fleet> =
        service.list(tenantId)

    @GetMapping("/{id}")
    fun get(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @PathVariable id: String,
    ): Fleet =
        service.get(tenantId, id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @Valid @RequestBody request: CreateFleetRequest,
    ): Fleet =
        service.create(tenantId, request)
}