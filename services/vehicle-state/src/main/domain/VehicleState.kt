package com.aifleet.state.domain

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class VehicleState(
    val tenantId: UUID,
    val vehicleId: UUID,
    val timestamp: Instant,
    val latitude: BigDecimal?,
    val longitude: BigDecimal?,
    val speedKph: BigDecimal?,
    val odometerKm: BigDecimal?,
    val battery: BatteryState?,
    val charging: ChargingState?,
    val telemetryEventId: UUID
) {
    fun isNewerThan(other: VehicleState): Boolean =
        timestamp.isAfter(other.timestamp) ||
            (timestamp == other.timestamp && telemetryEventId.toString() > other.telemetryEventId.toString())
}