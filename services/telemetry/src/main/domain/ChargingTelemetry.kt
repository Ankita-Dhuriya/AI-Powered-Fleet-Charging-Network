package com.aifleet.telemetry.domain

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class ChargingTelemetry(
    val chargingSessionId: UUID?,
    val powerKw: BigDecimal,
    val energyDeliveredKwh: BigDecimal,
    val chargingStatus: ChargingStatus,
    val timestamp: Instant
) {
    init {
        require(powerKw >= BigDecimal.ZERO) { "Charging power cannot be negative" }
        require(energyDeliveredKwh >= BigDecimal.ZERO) {
            "Delivered energy cannot be negative"
        }
    }

    enum class ChargingStatus {
        IDLE,
        STARTING,
        CHARGING,
        PAUSED,
        COMPLETED,
        FAILED
    }
}