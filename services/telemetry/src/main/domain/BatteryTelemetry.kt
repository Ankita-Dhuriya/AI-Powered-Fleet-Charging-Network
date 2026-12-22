package com.aifleet.telemetry.domain

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class BatteryTelemetry(
    val batteryId: UUID?,
    val stateOfChargePercent: BigDecimal,
    val stateOfHealthPercent: BigDecimal? = null,
    val voltage: BigDecimal? = null,
    val currentAmps: BigDecimal? = null,
    val temperatureCelsius: BigDecimal? = null,
    val timestamp: Instant
) {
    init {
        require(stateOfChargePercent in BigDecimal.ZERO..BigDecimal("100")) {
            "Battery state of charge must be between 0 and 100"
        }

        stateOfHealthPercent?.let {
            require(it in BigDecimal.ZERO..BigDecimal("100")) {
                "Battery state of health must be between 0 and 100"
            }
        }
    }
}