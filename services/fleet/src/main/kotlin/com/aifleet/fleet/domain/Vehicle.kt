package com.aifleet.fleet.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.util.UUID

data class Vehicle(
    val id: String = UUID.randomUUID().toString(),
    val tenantId: String,
    val fleetId: String,
    val externalId: String,
    val name: String,
    val batteryCapacityKwh: BigDecimal,
    val maximumChargePowerKw: BigDecimal,
    val currentSocPercent: BigDecimal = DEFAULT_SOC_PERCENT,
    val active: Boolean = true,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = createdAt,
) {
    init {
        require(id.isNotBlank()) { "id must not be blank" }
        require(tenantId.isNotBlank()) { "tenantId must not be blank" }
        require(fleetId.isNotBlank()) { "fleetId must not be blank" }
        require(externalId.isNotBlank()) { "externalId must not be blank" }
        require(name.isNotBlank()) { "name must not be blank" }
        require(batteryCapacityKwh > BigDecimal.ZERO) {
            "batteryCapacityKwh must be positive"
        }
        require(maximumChargePowerKw >= BigDecimal.ZERO) {
            "maximumChargePowerKw must not be negative"
        }
        require(
            currentSocPercent >= BigDecimal.ZERO &&
                currentSocPercent <= HUNDRED_PERCENT,
        ) {
            "currentSocPercent must be between 0 and 100"
        }
    }

    fun updateSoc(newSocPercent: BigDecimal, now: Instant = Instant.now()): Vehicle {
        val scaled = newSocPercent.setScale(2, RoundingMode.HALF_UP)
        return copy(currentSocPercent = scaled, updatedAt = now)
    }

    companion object {
        val DEFAULT_SOC_PERCENT: BigDecimal = BigDecimal("50.00")
        private val HUNDRED_PERCENT: BigDecimal = BigDecimal("100.00")
    }
}