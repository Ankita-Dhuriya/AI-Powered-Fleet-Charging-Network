package com.aifleet.fleet.dto

import java.math.BigDecimal
import java.time.Instant

data class VehicleResponse(
    val id: String,
    val tenantId: String,
    val fleetId: String,
    val depotId: String?,
    val externalId: String,
    val name: String,
    val status: String,
    val currentSocPercent: BigDecimal,
    val batteryCapacityKwh: BigDecimal,
    val maximumChargePowerKw: BigDecimal,
    val odometerKm: BigDecimal,
    val lastTelemetryAt: Instant?,
)