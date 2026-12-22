package com.aifleet.telemetry.domain

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class VehicleTelemetry(
    val eventId: UUID,
    val tenantId: UUID,
    val vehicleId: UUID,
    val timestamp: Instant,
    val latitude: BigDecimal?,
    val longitude: BigDecimal?,
    val speedKph: BigDecimal?,
    val odometerKm: BigDecimal?,
    val battery: BatteryTelemetry?,
    val charging: ChargingTelemetry?,
    val metadata: Map<String, String> = emptyMap()
) {
    init {
        require(eventId != UUID(0, 0)) { "eventId must be valid" }
        require(tenantId != UUID(0, 0)) { "tenantId must be valid" }
        require(vehicleId != UUID(0, 0)) { "vehicleId must be valid" }

        latitude?.let { require(it >= BigDecimal("-90") && it <= BigDecimal("90")) }
        longitude?.let { require(it >= BigDecimal("-180") && it <= BigDecimal("180")) }
        speedKph?.let { require(it >= BigDecimal.ZERO) }
        odometerKm?.let { require(it >= BigDecimal.ZERO) }
    }
}