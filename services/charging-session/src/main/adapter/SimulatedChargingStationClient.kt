package com.aifleet.charging.adapter

import com.aifleet.charging.domain.ChargingCommand
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class SimulatedChargingStationClient : ChargingStationClient {

    override fun start(
        stationId: String,
        connectorId: String,
        command: ChargingCommand,
    ): ChargingStationResult {
        val power = command.requestedPowerKw
            ?: BigDecimal.ZERO

        require(power >= BigDecimal.ZERO)

        return ChargingStationResult(
            accepted = true,
            actualPowerKw = power,
            message = "Simulated charging started",
        )
    }

    override fun stop(
        stationId: String,
        connectorId: String,
        command: ChargingCommand,
    ): ChargingStationResult =
        ChargingStationResult(
            accepted = true,
            actualPowerKw = BigDecimal.ZERO,
            message = "Simulated charging stopped",
        )
}