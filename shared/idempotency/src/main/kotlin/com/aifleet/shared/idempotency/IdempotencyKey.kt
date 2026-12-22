// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.idempotency

import java.util.UUID

/**
 * Tenant-scoped idempotency key supplied by a client for a mutating request.
 *
 * The key itself identifies a logical operation. The request fingerprint
 * identifies the exact request payload associated with that operation.
 *
 * A client may therefore safely retry:
 *
 *     same tenant + same key + same fingerprint
 *
 * but must not reuse:
 *
 *     same tenant + same key + different fingerprint
 */
@JvmInline
value class IdempotencyKey private constructor(
    val value: String
) {

    init {
        require(value.length in MIN_LENGTH..MAX_LENGTH) {
            "Idempotency key must contain between $MIN_LENGTH and $MAX_LENGTH characters"
        }

        require(value.all { it.isLetterOrDigit() || it in "-_.:" }) {
            "Idempotency key contains unsupported characters"
        }
    }

    override fun toString(): String = value

    companion object {

        private const val MIN_LENGTH = 8
        private const val MAX_LENGTH = 255

        /**
         * Creates a validated key from an externally supplied value.
         */
        fun of(value: String): IdempotencyKey {
            val normalized = value.trim()

            require(normalized.isNotEmpty()) {
                "Idempotency key must not be blank"
            }

            return IdempotencyKey(normalized)
        }

        /**
         * Generates a UUID-backed key suitable for internal callers that need
         * idempotent semantics but do not expose the key directly to users.
         */
        fun generate(): IdempotencyKey =
            IdempotencyKey(UUID.randomUUID().toString())
    }
}