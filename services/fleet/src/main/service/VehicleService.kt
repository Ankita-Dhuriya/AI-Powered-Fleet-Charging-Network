package com.aifleet.fleet.service

import com.aifleet.fleet.domain.Vehicle
import com.aifleet.fleet.dto.*
import com.aifleet.fleet.repository.VehicleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

class VehicleNotFoundException(id: String) :
    RuntimeException("Vehicle not found: $id")

class DuplicateVehicleException(externalId: String) :
    RuntimeException("Vehicle already exists: $externalId")

@Service
class VehicleService(
    private val repository: VehicleRepository,
) {

    @Transactional(readOnly = true)
    fun list(
        tenantId: String,
        fleetId: String?,
    ): List<Vehicle> =
        if (fleetId == null) {
            repository.findAllByTenantId(tenantId)
        } else {
            repository.findAllByTenantIdAndFleetId(
                tenantId,
                fleetId,
            )
        }

    @Transactional(readOnly = true)
    fun get(
        tenantId: String,
        id: String,
    ): Vehicle =
        repository.findByTenantIdAndId(tenantId, id)
            ?: throw VehicleNotFoundException(id)

    @Transactional
    fun create(
        tenantId: String,
        request: CreateVehicleRequest,
    ): Vehicle {
        if (
            repository.existsByTenantIdAndExternalId(
                tenantId,
                request.externalId,
            )
        ) {
            throw DuplicateVehicleException(
                request.externalId,
            )
        }

        validateSoc(request.currentSocPercent)

        return repository.save(
            Vehicle(
                tenantId = tenantId,
                fleetId = request.fleetId,
                depotId = request.depotId,
                batteryProfileId = request.batteryProfileId,
                externalId = request.externalId.trim(),
                name = request.name.trim(),
                currentSocPercent = request.currentSocPercent,
                batteryCapacityKwh =
                    request.batteryCapacityKwh,
                maximumChargePowerKw =
                    request.maximumChargePowerKw,
                odometerKm = request.odometerKm,
            ),
        )
    }

    @Transactional
    fun update(
        tenantId: String,
        id: String,
        request: UpdateVehicleRequest,
    ): Vehicle {
        val vehicle = get(tenantId, id)

        request.name?.let {
            require(it.isNotBlank())
            vehicle.name = it.trim()
        }

        request.depotId?.let {
            vehicle.depotId = it
        }

        request.currentSocPercent?.let {
            validateSoc(it)
            vehicle.currentSocPercent = it
        }

        request.status?.let {
            vehicle.status = parseStatus(it)
        }

        request.odometerKm?.let {
            require(it >= BigDecimal.ZERO)
            vehicle.odometerKm = it
        }

        return repository.save(vehicle)
    }

    private fun validateSoc(value: BigDecimal) {
        require(
            value >= BigDecimal.ZERO &&
                value <= BigDecimal("100"),
        ) {
            "State of charge must be between 0 and 100."
        }
    }

    private fun parseStatus(value: String): Vehicle.Status =
        runCatching {
            Vehicle.Status.valueOf(value.uppercase())
        }.getOrElse {
            throw IllegalArgumentException(
                "Unsupported vehicle status: $value",
            )
        }
}