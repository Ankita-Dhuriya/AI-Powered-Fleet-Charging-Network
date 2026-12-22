// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.validation

import com.aifleet.shared.errors.ValidationException
import com.aifleet.shared.errors.ValidationViolation
import java.math.BigDecimal
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Domain validation rules for charging requirements and charging sessions.
 */
class ChargingValidator {

    fun validateRequirement(
        vehicleId: UUID,
        targetSocPercent: BigDecimal,
        minimumSocPercent: BigDecimal,
        windowStart: Instant,
        windowEnd: Instant,
        requestedPowerKw: BigDecimal?
    ) {
        val violations = mutableListOf<ValidationViolation>()

        if (targetSocPercent !in BigDecimal.ZERO..MAX_SOC) {
            violations += ValidationViolation(
                field = "targetSocPercent",
                message = "Target SOC must be between 0 and 100.",
                rejectedValue = targetSocPercent
            )
        }

        if (minimumSocPercent !in BigDecimal.ZERO..MAX_SOC) {
            violations += ValidationViolation(
                field = "minimumSocPercent",
                message = "Minimum SOC must be between 0 and 100.",
                rejectedValue = minimumSocPercent
            )
        }

        if (targetSocPercent < minimumSocPercent) {
            violations += ValidationViolation(
                field = "targetSocPercent",
                message = "Target SOC must be greater than or equal to minimum SOC.",
                rejectedValue = targetSocPercent
            )
        }

        if (!windowEnd.isAfter(windowStart)) {
            violations += ValidationViolation(
                field = "windowEnd",
                message = "Charging window end must be after its start."
            )
        }

        if (Duration.between(windowStart, windowEnd) > MAX_CHARGING_WINDOW) {
            violations += ValidationViolation(
                field = "windowEnd",
                message = "Charging window cannot exceed 24 hours."
            )
        }

        if (requestedPowerKw != null &&
            (requestedPowerKw <= BigDecimal.ZERO || requestedPowerKw > MAX_POWER_KW)
        ) {
            violations += ValidationViolation(
                field = "requestedPowerKw",
                message = "Requested charging power must be greater than zero and at most 1,000 kW.",
                rejectedValue = requestedPowerKw
            )
        }

        if (violations.isNotEmpty()) {
            throw ValidationException(
                message = "Charging requirement validation failed for vehicle $vehicleId.",
                violations = violations
            )
        }
    }

    fun validateSocTransition(
        currentSocPercent: BigDecimal,
        newSocPercent: BigDecimal
    ) {
        ValidationUtils.requirePercentage(
            "currentSocPercent",
            currentSocPercent
        )

        ValidationUtils.requirePercentage(
            "newSocPercent",
            newSocPercent
        )

        if (newSocPercent < currentSocPercent) {
            throw ValidationException.single(
                field = "newSocPercent",
                message = "Charging telemetry cannot decrease SOC.",
                rejectedValue = newSocPercent
            )
        }
    }

    fun validateEnergyTransfer(
        energyKwh: BigDecimal,
        duration: Duration,
        powerKw: BigDecimal
    ) {
        require(energyKwh >= BigDecimal.ZERO) {
            "Energy transferred cannot be negative"
        }

        require(!duration.isNegative && !duration.isZero) {
            "Charging duration must be positive"
        }

        require(powerKw > BigDecimal.ZERO) {
            "Charging power must be positive"
        }

        val theoreticalMaximum =
            powerKw.multiply(
                BigDecimal(duration.toMillis())
                    .divide(BigDecimal(3_600_000))
            )

        if (energyKwh > theoreticalMaximum.multiply(MAX_ENERGY_TOLERANCE)) {
            throw ValidationException.single(
                field = "energyKwh",
                message = "Reported energy exceeds physically possible transfer.",
                rejectedValue = energyKwh
            )
        }
    }

    companion object {
        private val MAX_SOC = BigDecimal("100")
        private val MAX_POWER_KW = BigDecimal("1000")
        private val MAX_CHARGING_WINDOW = Duration.ofHours(24)
        private val MAX_ENERGY_TOLERANCE = BigDecimal("1.10")
    }
}