// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.errors

/**
 * Indicates that the requested resource does not exist or is not visible
 * within the caller's tenant boundary.
 *
 * The generic RESOURCE_NOT_FOUND code can be used when exposing resource
 * existence would itself disclose sensitive information.
 */
open class NotFoundException(
    message: String,
    errorCode: ErrorCode = ErrorCode.RESOURCE_NOT_FOUND,
    cause: Throwable? = null,
    details: Map<String, Any?> = emptyMap()
) : DomainException(
    message = message,
    errorCode = errorCode,
    cause = cause,
    details = details
)