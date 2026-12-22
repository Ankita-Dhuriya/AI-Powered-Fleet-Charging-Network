package com.aifleet.scheduler.domain

import java.time.Instant
import java.util.UUID

data class ChargingRequirement(
    val id: UUID,
    val tenantId: UUID,
    val vehicleId: UUID,
    val requiredEnergyKwh: Double,
    val minimumSocPercent: Double,
    val targetSocPercent: Double,
    val earliestStart: Instant,
    val deadline: Instant,
    val priority: Int = 0,
) {
    init {
        require(requiredEnergyKwh >= 0) {
            "requiredEnergyKwh cannot be negative"
        }
        require(minimumSocPercent in 0.0..100.0) {
            "minimumSocPercent must be between 0 and 100"
        }
        require(targetSocPercent in 0.0..100.0) {
            "targetSocPercent must be between 0 and 100"
        }
        require(targetSocPercent >= minimumSocPercent) {
            "target SOC cannot be below minimum SOC"
        }
        require(deadline.isAfter(earliestStart)) {
            "deadline must be after earliestStart"
        }
        require(priority >= 0) {
            "priority cannot be negative"
        }
    }
}