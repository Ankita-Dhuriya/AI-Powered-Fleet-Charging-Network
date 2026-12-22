package com.aifleet.fleet.mapper

import com.aifleet.fleet.domain.Vehicle
import com.aifleet.fleet.dto.VehicleResponse
import org.springframework.stereotype.Component

@Component
class FleetMapper {

    fun toVehicleResponse(
        vehicle: Vehicle,
    ): VehicleResponse =
        VehicleResponse(
            id = requireNotNull(vehicle.id),
            tenantId = vehicle.tenantId,
            fleetId = vehicle.fleetId,
            depotId = vehicle.depotId,
            externalId = vehicle.externalId,
            name = vehicle.name,
            status = vehicle.status.name,
            currentSocPercent = vehicle.currentSocPercent,
            batteryCapacityKwh = vehicle.batteryCapacityKwh,
            maximumChargePowerKw = vehicle.maximumChargePowerKw,
            odometerKm = vehicle.odometerKm,
            lastTelemetryAt = vehicle.lastTelemetryAt,
        )
}