package com.aifleet.state.service

import com.aifleet.state.domain.*
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Service
class StateProjectionService(
    private val vehicleStateService: VehicleStateService
) {
    fun project(envelope: TelemetryEnvelope): VehicleStateService.ProjectionResult {
        val data = envelope.data

        val state = VehicleState(
            tenantId = envelope.tenantId,
            vehicleId = envelope.vehicleId,
            timestamp = envelope.timestamp,
            latitude = data.latitude,
            longitude = data.longitude,
            speedKph = data.speedKph,
            odometerKm = data.odometerKm,
            battery = data.battery?.let {
                BatteryState(
                    it.stateOfChargePercent,
                    it.stateOfHealthPercent,
                    it.voltage,
                    it.currentAmps,
                    it.temperatureCelsius
                )
            },
            charging = data.charging?.let {
                ChargingState(
                    it.sessionId,
                    ChargingState.Status.valueOf(it.status.uppercase()),
                    it.powerKw,
                    it.energyDeliveredKwh
                )
            },
            telemetryEventId = envelope.eventId
        )

        return vehicleStateService.project(state)
    }

    data class TelemetryEnvelope(
        val eventId: UUID,
        val tenantId: UUID,
        val vehicleId: UUID,
        val timestamp: Instant,
        val data: TelemetryData
    )

    data class TelemetryData(
        val latitude: BigDecimal? = null,
        val longitude: BigDecimal? = null,
        val speedKph: BigDecimal? = null,
        val odometerKm: BigDecimal? = null,
        val battery: BatteryData? = null,
        val charging: ChargingData? = null
    )

    data class BatteryData(
        val stateOfChargePercent: BigDecimal,
        val stateOfHealthPercent: BigDecimal? = null,
        val voltage: BigDecimal? = null,
        val currentAmps: BigDecimal? = null,
        val temperatureCelsius: BigDecimal? = null
    )

    data class ChargingData(
        val sessionId: UUID? = null,
        val status: String,
        val powerKw: BigDecimal,
        val energyDeliveredKwh: BigDecimal
    )
}