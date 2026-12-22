// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.errors

/**
 * Represents domain-level validation failures that occur after transport
 * validation has succeeded.
 *
 * Examples:
 * - requested target SOC is below current SOC;
 * - charging window ends before it starts;
 * - schedule violates a business constraint;
 * - requested charging power exceeds a connector capability.
 */
class ValidationException(
    message: String,
    val violations: List<ValidationViolation> = emptyList(),
    details: Map<String, Any?> = emptyMap(),
    cause: Throwable? = null
) : DomainException(
    message = message,
    errorCode = ErrorCode.VALIDATION_FAILED,
    cause = cause,
    details = details
) {

    init {
        require(violations.all { it.field.isNotBlank() }) {
            "Validation violation fields must not be blank"
        }
    }

    companion object {

        fun single(
            field: String,
            message: String,
            rejectedValue: Any? = null
        ): ValidationException =
            ValidationException(
                message = "Validation failed",
                violations = listOf(
                    ValidationViolation(
                        field = field,
                        message = message,
                        rejectedValue = rejectedValue
                    )
                )
            )

        fun multiple(
            violations: List<ValidationViolation>
        ): ValidationException =
            ValidationException(
                message = "One or more validation rules failed",
                violations = violations
            )
    }
}

data class ValidationViolation(
    val field: String,
    val message: String,
    val rejectedValue: Any? = null,
    val code: String? = null
)