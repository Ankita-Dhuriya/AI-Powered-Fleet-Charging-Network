// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.idempotency

import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Persistent state of an idempotent operation.
 *
 * The record contains enough information to:
 *
 * 1. detect duplicate requests;
 * 2. detect accidental key reuse;
 * 3. coordinate concurrent callers;
 * 4. replay a completed response;
 * 5. recover abandoned in-progress operations.
 *
 * Response bodies should only contain data that is safe to persist and replay.
 * Sensitive credentials, access tokens and secrets must never be stored here.
 */
data class IdempotencyRecord(
    val id: UUID,
    val tenantId: UUID,
    val key: IdempotencyKey,
    val requestHash: String,
    val status: Status,
    val createdAt: Instant,
    val updatedAt: Instant,
    val expiresAt: Instant,
    val responseStatus: Int? = null,
    val responseBody: String? = null,
    val responseContentType: String? = null,
    val errorCode: String? = null,
    val errorMessage: String? = null
) {

    init {
        require(requestHash.isNotBlank()) {
            "Request hash must not be blank"
        }

        require(requestHash.length <= MAX_REQUEST_HASH_LENGTH) {
            "Request hash exceeds the supported length"
        }

        require(!expiresAt.isBefore(createdAt)) {
            "Idempotency record expiration cannot precede creation"
        }

        require(!updatedAt.isBefore(createdAt)) {
            "Idempotency record update time cannot precede creation"
        }

        if (status == Status.COMPLETED) {
            require(responseStatus != null) {
                "Completed idempotency records must contain an HTTP response status"
            }
        }

        if (responseStatus != null) {
            require(responseStatus in MIN_HTTP_STATUS..MAX_HTTP_STATUS) {
                "Invalid HTTP response status: $responseStatus"
            }
        }
    }

    /**
     * Indicates whether the record is still inside its retention window.
     */
    fun isExpired(now: Instant = Instant.now()): Boolean =
        !expiresAt.isAfter(now)

    /**
     * Indicates whether the operation is currently owned by an active
     * request.
     */
    fun isInProgress(): Boolean =
        status == Status.IN_PROGRESS

    /**
     * Indicates that a response can be replayed to a duplicate request.
     */
    fun isReplayable(): Boolean =
        status == Status.COMPLETED &&
            responseStatus != null

    /**
     * Indicates that an in-progress operation has exceeded the configured
     * recovery period.
     */
    fun isStale(
        now: Instant = Instant.now(),
        staleAfter: Duration = DEFAULT_STALE_AFTER
    ): Boolean {
        require(!staleAfter.isNegative && !staleAfter.isZero) {
            "Stale-after duration must be positive"
        }

        return status == Status.IN_PROGRESS &&
            Duration.between(updatedAt, now) >= staleAfter
    }

    enum class Status {
        IN_PROGRESS,
        COMPLETED,
        FAILED
    }

    companion object {
        private const val MIN_HTTP_STATUS = 100
        private const val MAX_HTTP_STATUS = 599
        private const val MAX_REQUEST_HASH_LENGTH = 128

        val DEFAULT_STALE_AFTER: Duration =
            Duration.ofMinutes(5)
    }
}

/**
 * Result of attempting to acquire an idempotency record.
 */
sealed interface IdempotencyAcquisition {

    /**
     * This caller successfully owns execution of the operation.
     */
    data class Acquired(
        val record: IdempotencyRecord
    ) : IdempotencyAcquisition

    /**
     * A completed operation exists and its response should be returned
     * without executing the business operation again.
     */
    data class Replay(
        val record: IdempotencyRecord
    ) : IdempotencyAcquisition

    /**
     * Another request currently owns execution of the same operation.
     */
    data class InProgress(
        val record: IdempotencyRecord
    ) : IdempotencyAcquisition
}