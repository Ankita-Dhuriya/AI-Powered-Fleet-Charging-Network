package com.aifleet.state.domain

import java.math.BigDecimal

data class BatteryState(
    val stateOfChargePercent: BigDecimal,
    val stateOfHealthPercent: BigDecimal?,
    val voltage: BigDecimal?,
    val currentAmps: BigDecimal?,
    val temperatureCelsius: BigDecimal?
) {
    init {
        require(stateOfChargePercent >= BigDecimal.ZERO)
        require(stateOfChargePercent <= BigDecimal("100"))
        stateOfHealthPercent?.let {
            require(it >= BigDecimal.ZERO && it <= BigDecimal("100"))
        }
    }
}