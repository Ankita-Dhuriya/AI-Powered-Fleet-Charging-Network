// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.validation

import com.aifleet.shared.errors.ValidationException
import com.aifleet.shared.errors.ValidationViolation
import java.math.BigDecimal

/**
 * Reusable low-level validation primitives.
 */
object ValidationUtils {

    fun requireNotBlank(
        field: String,
        value: String
    ) {
        if (value.isBlank()) {
            throw ValidationException.single(
                field = field,
                message = "$field must not be blank."
            )
        }
    }

    fun requirePercentage(
        field: String,
        value: BigDecimal
    ) {
        requirePercentage(
            field = field,
            value = value,
            violations = mutableListOf()
        ).also { violations ->
            if (violations.isNotEmpty()) {
                throw ValidationException(
                    message = "Percentage validation failed.",
                    violations = violations
                )
            }
        }
    }

    fun requirePercentage(
        field: String,
        value: BigDecimal,
        violations: MutableList<ValidationViolation>
    ): MutableList<ValidationViolation> {
        if (value < BigDecimal.ZERO || value > BigDecimal("100")) {
            violations += ValidationViolation(
                field = field,
                message = "$field must be between 0 and 100.",
                rejectedValue = value
            )
        }

        return violations
    }

    fun requirePositive(
        field: String,
        value: BigDecimal
    ) {
        if (value <= BigDecimal.ZERO) {
            throw ValidationException.single(
                field = field,
                message = "$field must be greater than zero.",
                rejectedValue = value
            )
        }
    }

    fun requireNonNegative(
        field: String,
        value: BigDecimal
    ) {
        if (value < BigDecimal.ZERO) {
            throw ValidationException.single(
                field = field,
                message = "$field cannot be negative.",
                rejectedValue = value
            )
        }
    }

    fun requireRange(
        field: String,
        value: BigDecimal,
        minimum: BigDecimal,
        maximum: BigDecimal
    ) {
        require(minimum <= maximum) {
            "Minimum must not exceed maximum"
        }

        if (value < minimum || value > maximum) {
            throw ValidationException.single(
                field = field,
                message = "$field must be between $minimum and $maximum.",
                rejectedValue = value
            )
        }
    }
}