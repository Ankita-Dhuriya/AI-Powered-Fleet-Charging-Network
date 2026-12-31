package com.aifleet.fleet.service

import com.aifleet.fleet.domain.Vehicle
import com.aifleet.fleet.dto.CreateVehicleRequest
import com.aifleet.fleet.dto.UpdateVehicleRequest
import com.aifleet.fleet.mapper.FleetMapper
import com.aifleet.fleet.repository.VehicleRepository
import java.time.Clock

class VehicleService(
    private val repository: VehicleRepository,
    private val clock: Clock = Clock.systemUTC(),
) {

    fun create(
        tenantId: String,
        request: CreateVehicleRequest,
    ): Vehicle {
        val normalizedTenantId = tenantId.trim()
        require(normalizedTenantId.isNotEmpty()) { "tenantId must not be blank" }

        val normalizedExternalId = request.externalId.trim()
        require(normalizedExternalId.isNotEmpty()) { "externalId must not be blank" }

        if (repository.existsByTenantIdAndExternalId(normalizedTenantId, normalizedExternalId)) {
            throw IllegalStateException(
                "Vehicle with externalId '$normalizedExternalId' already exists for tenant '$normalizedTenantId'",
            )
        }

        val now = clock.instant()
        val vehicle = FleetMapper.toVehicle(normalizedTenantId, request, now)
        return repository.save(vehicle)
    }

    fun update(
        tenantId: String,
        vehicleId: String,
        request: UpdateVehicleRequest,
    ): Vehicle {
        val existing = repository.findByIdAndTenantId(vehicleId, tenantId)
            ?: throw NoSuchElementException("Vehicle '$vehicleId' not found for tenant '$tenantId'")

        val updated = FleetMapper.applyUpdate(existing, request, clock.instant())
        return repository.save(updated)
    }
}