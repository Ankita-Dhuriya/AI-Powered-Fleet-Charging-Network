package com.aifleet.fleet.dto

import jakarta.validation.constraints.*
import java.math.BigDecimal

data class UpdateVehicleRequest(
    @field:Size(max = 150)
    val name: String? = null,

    val depotId: String? = null,

    @field:DecimalMin("0.0")
    @field:DecimalMax("100.0")
    val currentSocPercent: BigDecimal? = null,

    val status: String? = null,

    @field:DecimalMin("0.0")
    val odometerKm: BigDecimal? = null,
)