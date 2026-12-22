package com.aifleet.charging.adapter

import com.aifleet.charging.domain.ChargingCommand
import java.math.BigDecimal

data class ChargingStationResult(
    val accepted: Boolean,
    val actualPowerKw: BigDecimal?,
    val message: String? = null,
)

interface ChargingStationClient {

    fun start(
        stationId: String,
        connectorId: String,
        command: ChargingCommand,
    ): ChargingStationResult

    fun stop(
        stationId: String,
        connectorId: String,
        command: ChargingCommand,
    ): ChargingStationResult
}