// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.errors

/**
 * Base exception for expected business/domain failures.
 *
 * Domain exceptions are safe for the API exception handler to translate into
 * structured client-facing responses. Unexpected infrastructure failures
 * should not extend this class because their internal details must not be
 * exposed to API consumers.
 */
open class DomainException(
    override val message: String,
    val errorCode: ErrorCode,
    cause: Throwable? = null,
    val details: Map<String, Any?> = emptyMap()
) : RuntimeException(message, cause) {

    init {
        require(message.isNotBlank()) {
            "Domain exception message must not be blank"
        }

        require(details.keys.all { it.isNotBlank() }) {
            "Domain exception detail keys must not be blank"
        }
    }
}