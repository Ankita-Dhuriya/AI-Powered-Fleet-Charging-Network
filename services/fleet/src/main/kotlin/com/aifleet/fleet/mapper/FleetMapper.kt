package com.aifleet.fleet.mapper

import com.aifleet.fleet.domain.Vehicle
import com.aifleet.fleet.dto.CreateVehicleRequest
import com.aifleet.fleet.dto.UpdateVehicleRequest
import com.aifleet.fleet.dto.VehicleResponse
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant

object FleetMapper {

    fun toVehicle(
        tenantId: String,
        request: CreateVehicleRequest,
        now: Instant = Instant.now(),
    ): Vehicle {
        val normalizedTenantId = requireNonBlank(tenantId, "tenantId")
        val normalizedFleetId = requireNonBlank(request.fleetId, "fleetId")
        val normalizedExternalId = requireNonBlank(request.externalId, "externalId")
        val normalizedName = requireNonBlank(request.name, "name")

        val batteryCapacity = request.batteryCapacityKwh.setScale(2, RoundingMode.HALF_UP)
        val maxChargePower = request.maximumChargePowerKw.setScale(2, RoundingMode.HALF_UP)
        val initialSoc = (request.initialSocPercent ?: Vehicle.DEFAULT_SOC_PERCENT)
            .setScale(2, RoundingMode.HALF_UP)

        return Vehicle(
            tenantId = normalizedTenantId,
            fleetId = normalizedFleetId,
            externalId = normalizedExternalId,
            name = normalizedName,
            batteryCapacityKwh = batteryCapacity,
            maximumChargePowerKw = maxChargePower,
            currentSocPercent = initialSoc,
            createdAt = now,
            updatedAt = now,
        )
    }

    fun applyUpdate(
        existing: Vehicle,
        request: UpdateVehicleRequest,
        now: Instant = Instant.now(),
    ): Vehicle {
        val updatedName = request.name?.let { requireNonBlank(it, "name") } ?: existing.name
        val updatedFleetId = request.fleetId?.let { requireNonBlank(it, "fleetId") } ?: existing.fleetId
        val updatedBattery = request.batteryCapacityKwh?.setScale(2, RoundingMode.HALF_UP)
            ?: existing.batteryCapacityKwh
        val updatedPower = request.maximumChargePowerKw?.setScale(2, RoundingMode.HALF_UP)
            ?: existing.maximumChargePowerKw
        val updatedSoc = request.currentSocPercent?.setScale(2, RoundingMode.HALF_UP)
            ?: existing.currentSocPercent

        return existing.copy(
            fleetId = updatedFleetId,
            name = updatedName,
            batteryCapacityKwh = updatedBattery,
            maximumChargePowerKw = updatedPower,
            currentSocPercent = updatedSoc,
            active = request.active ?: existing.active,
            updatedAt = now,
        )
    }

    fun toResponse(vehicle: Vehicle): VehicleResponse =
        VehicleResponse(
            id = vehicle.id,
            tenantId = vehicle.tenantId,
            fleetId = vehicle.fleetId,
            externalId = vehicle.externalId,
            name = vehicle.name,
            batteryCapacityKwh = vehicle.batteryCapacityKwh,
            maximumChargePowerKw = vehicle.maximumChargePowerKw,
            currentSocPercent = vehicle.currentSocPercent,
            active = vehicle.active,
        )

    private fun requireNonBlank(value: String, field: String): String {
        val trimmed = value.trim()
        require(trimmed.isNotEmpty()) { "$field must not be blank" }
        return trimmed
    }
}