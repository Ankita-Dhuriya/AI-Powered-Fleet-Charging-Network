// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.errors

/**
 * Indicates that an operation cannot be completed because it conflicts with
 * the current state of the resource.
 *
 * Typical examples:
 * - duplicate resource creation;
 * - optimistic-lock/version conflict;
 * - charging connector already occupied;
 * - vehicle already assigned to another schedule;
 * - idempotency key reused with a different request.
 */
open class ConflictException(
    message: String,
    errorCode: ErrorCode = ErrorCode.CONFLICT,
    cause: Throwable? = null,
    details: Map<String, Any?> = emptyMap()
) : DomainException(
    message = message,
    errorCode = errorCode,
    cause = cause,
    details = details
)