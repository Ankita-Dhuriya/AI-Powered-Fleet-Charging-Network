
package com.aifleet.fleet.dto

import jakarta.validation.constraints.*
import java.math.BigDecimal

data class CreateVehicleRequest(
    @field:NotBlank
    @field:Size(max = 100)
    val externalId: String,

    @field:NotBlank
    @field:Size(max = 150)
    val name: String,

    @field:NotBlank
    val fleetId: String,

    val depotId: String? = null,

    val batteryProfileId: String? = null,

    @field:DecimalMin("0.0")
    @field:DecimalMax("100.0")
    val currentSocPercent: BigDecimal = BigDecimal("50.00"),

    @field:DecimalMin("0.001")
    val batteryCapacityKwh: BigDecimal,

    @field:DecimalMin("0.001")
    val maximumChargePowerKw: BigDecimal,

    @field:DecimalMin("0.0")
    val odometerKm: BigDecimal = BigDecimal.ZERO,
)