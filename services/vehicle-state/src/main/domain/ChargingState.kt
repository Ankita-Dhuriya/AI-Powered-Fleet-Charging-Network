package com.aifleet.state.domain

import java.math.BigDecimal
import java.util.UUID

data class ChargingState(
    val sessionId: UUID?,
    val status: Status,
    val powerKw: BigDecimal,
    val energyDeliveredKwh: BigDecimal
) {
    init {
        require(powerKw >= BigDecimal.ZERO)
        require(energyDeliveredKwh >= BigDecimal.ZERO)
    }

    enum class Status {
        IDLE,
        STARTING,
        CHARGING,
        PAUSED,
        COMPLETED,
        FAILED
    }
}