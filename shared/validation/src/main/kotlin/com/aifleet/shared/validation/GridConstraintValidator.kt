// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.validation

import com.aifleet.shared.errors.ValidationException
import com.aifleet.shared.errors.ValidationViolation
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * Validates grid operating constraints used by charging optimization.
 */
class GridConstraintValidator {

    fun validate(
        depotId: UUID,
        validFrom: Instant,
        validTo: Instant,
        maximumPowerKw: BigDecimal,
        minimumPowerKw: BigDecimal = BigDecimal.ZERO,
        reserveMarginPercent: BigDecimal = BigDecimal.ZERO
    ) {
        val violations = mutableListOf<ValidationViolation>()

        if (!validTo.isAfter(validFrom)) {
            violations += ValidationViolation(
                field = "validTo",
                message = "Constraint validity end must be after its start."
            )
        }

        if (maximumPowerKw <= BigDecimal.ZERO) {
            violations += ValidationViolation(
                field = "maximumPowerKw",
                message = "Maximum grid power must be greater than zero.",
                rejectedValue = maximumPowerKw
            )
        }

        if (minimumPowerKw < BigDecimal.ZERO) {
            violations += ValidationViolation(
                field = "minimumPowerKw",
                message = "Minimum grid power cannot be negative.",
                rejectedValue = minimumPowerKw
            )
        }

        if (minimumPowerKw > maximumPowerKw) {
            violations += ValidationViolation(
                field = "minimumPowerKw",
                message = "Minimum grid power cannot exceed maximum grid power.",
                rejectedValue = minimumPowerKw
            )
        }

        if (reserveMarginPercent < BigDecimal.ZERO ||
            reserveMarginPercent > BigDecimal("100")
        ) {
            violations += ValidationViolation(
                field = "reserveMarginPercent",
                message = "Reserve margin must be between 0 and 100 percent.",
                rejectedValue = reserveMarginPercent
            )
        }

        if (violations.isNotEmpty()) {
            throw ValidationException(
                message = "Grid constraint validation failed for depot $depotId.",
                violations = violations
            )
        }
    }

    fun validateRequestedPower(
        requestedPowerKw: BigDecimal,
        constraint: GridConstraint
    ) {
        if (requestedPowerKw < constraint.minimumPowerKw) {
            throw ValidationException.single(
                field = "requestedPowerKw",
                message = "Requested power is below the minimum grid operating level.",
                rejectedValue = requestedPowerKw
            )
        }

        if (requestedPowerKw > constraint.maximumPowerKw) {
            throw ValidationException.single(
                field = "requestedPowerKw",
                message = "Requested power exceeds the grid constraint.",
                rejectedValue = requestedPowerKw
            )
        }
    }

    data class GridConstraint(
        val maximumPowerKw: BigDecimal,
        val minimumPowerKw: BigDecimal = BigDecimal.ZERO
    ) {
        init {
            require(maximumPowerKw > BigDecimal.ZERO)
            require(minimumPowerKw >= BigDecimal.ZERO)
            require(minimumPowerKw <= maximumPowerKw)
        }
    }
}