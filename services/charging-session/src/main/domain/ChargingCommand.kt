package com.aifleet.charging.domain

import java.math.BigDecimal
import java.time.Instant

enum class ChargingCommandType {
    START,
    STOP,
    PAUSE,
    RESUME,
}

data class ChargingCommand(
    val sessionId: String,
    val commandId: String,
    val type: ChargingCommandType,
    val requestedPowerKw: BigDecimal? = null,
    val requestedAt: Instant = Instant.now(),
)