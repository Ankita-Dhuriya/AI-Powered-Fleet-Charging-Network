// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.logging

import java.util.UUID

/**
 * Validated distributed-request correlation identifier.
 */
@JvmInline
value class CorrelationId private constructor(
    val value: String
) {

    init {
        require(value.length <= MAX_LENGTH)
        require(value.isNotBlank())
    }

    override fun toString(): String = value

    companion object {
        private const val MAX_LENGTH = 128

        fun of(value: String): CorrelationId {
            val normalized = value.trim()

            require(normalized.isNotEmpty()) {
                "Correlation ID must not be blank"
            }

            require(normalized.length <= MAX_LENGTH) {
                "Correlation ID exceeds $MAX_LENGTH characters"
            }

            return CorrelationId(normalized)
        }

        fun generate(): CorrelationId =
            CorrelationId(UUID.randomUUID().toString())
    }
}