// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.validation

import com.aifleet.shared.errors.ValidationException
import com.aifleet.shared.errors.ValidationViolation
import java.math.BigDecimal
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Business validation for charging schedules.
 */
class ScheduleValidator {

    fun validateSchedule(
        vehicleId: UUID,
        startAt: Instant,
        endAt: Instant,
        requiredEnergyKwh: BigDecimal,
        requestedPowerKw: BigDecimal,
        minimumSocPercent: BigDecimal,
        targetSocPercent: BigDecimal
    ) {
        val violations = mutableListOf<ValidationViolation>()

        if (!endAt.isAfter(startAt)) {
            violations += ValidationViolation(
                field = "endAt",
                message = "Schedule end must be after schedule start."
            )
        }

        val duration = Duration.between(startAt, endAt)

        if (duration > MAX_SCHEDULE_DURATION) {
            violations += ValidationViolation(
                field = "endAt",
                message = "A schedule cannot exceed 24 hours."
            )
        }

        if (requiredEnergyKwh <= BigDecimal.ZERO) {
            violations += ValidationViolation(
                field = "requiredEnergyKwh",
                message = "Required energy must be greater than zero.",
                rejectedValue = requiredEnergyKwh
            )
        }

        if (requestedPowerKw <= BigDecimal.ZERO) {
            violations += ValidationViolation(
                field = "requestedPowerKw",
                message = "Requested charging power must be greater than zero.",
                rejectedValue = requestedPowerKw
            )
        }

        ValidationUtils.requirePercentage(
            "minimumSocPercent",
            minimumSocPercent,
            violations
        )

        ValidationUtils.requirePercentage(
            "targetSocPercent",
            targetSocPercent,
            violations
        )

        if (targetSocPercent < minimumSocPercent) {
            violations += ValidationViolation(
                field = "targetSocPercent",
                message = "Target SOC cannot be below minimum SOC.",
                rejectedValue = targetSocPercent
            )
        }

        if (violations.isNotEmpty()) {
            throw ValidationException(
                message = "Schedule validation failed for vehicle $vehicleId.",
                violations = violations
            )
        }
    }

    fun validateNoOverlap(
        assignments: List<TimeWindow>
    ) {
        val ordered = assignments.sortedBy(TimeWindow::startAt)

        val violations = ordered
            .zipWithNext()
            .mapNotNull { (current, next) ->
                if (next.startAt.isBefore(current.endAt)) {
                    ValidationViolation(
                        field = "assignments",
                        message = "Schedule assignments overlap.",
                        code = "SCHEDULE_OVERLAP"
                    )
                } else {
                    null
                }
            }

        if (violations.isNotEmpty()) {
            throw ValidationException(
                message = "Schedule contains overlapping assignments.",
                violations = violations
            )
        }
    }

    data class TimeWindow(
        val startAt: Instant,
        val endAt: Instant
    ) {
        init {
            require(endAt.isAfter(startAt))
        }
    }

    companion object {
        private val MAX_SCHEDULE_DURATION = Duration.ofHours(24)
    }
}