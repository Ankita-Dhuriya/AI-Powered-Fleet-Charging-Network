package com.aifleet.telemetry.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PositiveOrZero
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class TelemetryRequest(
    @field:NotNull
    val eventId: UUID?,

    @field:NotNull
    val tenantId: UUID?,

    @field:NotNull
    val vehicleId: UUID?,

    @field:NotNull
    val timestamp: Instant?,

    @field:DecimalMin("-90.0")
    @field:DecimalMax("90.0")
    val latitude: BigDecimal? = null,

    @field:DecimalMin("-180.0")
    @field:DecimalMax("180.0")
    val longitude: BigDecimal? = null,

    @field:PositiveOrZero
    val speedKph: BigDecimal? = null,

    @field:PositiveOrZero
    val odometerKm: BigDecimal? = null,

    @field:Valid
    val battery: BatteryRequest? = null,

    @field:Valid
    val charging: ChargingRequest? = null,

    val metadata: Map<String, String> = emptyMap()
) {
    data class BatteryRequest(
        val batteryId: UUID? = null,

        @field:DecimalMin("0")
        @field:DecimalMax("100")
        val stateOfChargePercent: BigDecimal,

        @field:DecimalMin("0")
        @field:DecimalMax("100")
        val stateOfHealthPercent: BigDecimal? = null,

        val voltage: BigDecimal? = null,
        val currentAmps: BigDecimal? = null,
        val temperatureCelsius: BigDecimal? = null
    )

    data class ChargingRequest(
        val chargingSessionId: UUID? = null,
        @field:PositiveOrZero val powerKw: BigDecimal,
        @field:PositiveOrZero val energyDeliveredKwh: BigDecimal,
        val chargingStatus: String
    )
}