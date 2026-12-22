// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.idempotency

import java.time.Instant
import java.util.UUID

/**
 * Persistence boundary for idempotency records.
 *
 * Implementations are expected to provide an atomic acquire operation backed
 * by the database. The service layer deliberately does not implement locking
 * in memory because service instances are horizontally scaled.
 */
interface IdempotencyRepository {

    /**
     * Atomically attempts to create ownership of an idempotent operation.
     *
     * Implementations must enforce uniqueness on:
     *
     *     (tenant_id, idempotency_key)
     *
     * at the database level.
     *
     * The operation must be safe when multiple application instances call it
     * concurrently.
     */
    fun acquire(
        tenantId: UUID,
        key: IdempotencyKey,
        requestHash: String,
        now: Instant,
        expiresAt: Instant
    ): IdempotencyAcquisition

    /**
     * Retrieves a record for the tenant/key pair.
     */
    fun find(
        tenantId: UUID,
        key: IdempotencyKey
    ): IdempotencyRecord?

    /**
     * Marks an owned operation as successfully completed and stores the
     * response that can subsequently be replayed.
     *
     * Implementations must only update a record that is currently
     * IN_PROGRESS and belongs to the supplied tenant/key pair.
     *
     * @return updated record, or null when ownership no longer exists.
     */
    fun complete(
        tenantId: UUID,
        key: IdempotencyKey,
        requestHash: String,
        responseStatus: Int,
        responseBody: String?,
        responseContentType: String?,
        completedAt: Instant
    ): IdempotencyRecord?

    /**
     * Marks an owned operation as failed.
     *
     * The persisted error is intentionally limited to a stable error code and
     * safe public message. Stack traces and infrastructure details must never
     * be persisted.
     *
     * @return updated record, or null when ownership no longer exists.
     */
    fun fail(
        tenantId: UUID,
        key: IdempotencyKey,
        requestHash: String,
        errorCode: String,
        errorMessage: String,
        failedAt: Instant
    ): IdempotencyRecord?

    /**
     * Deletes expired records.
     *
     * This is normally invoked by a scheduled maintenance process rather than
     * on the request path.
     */
    fun deleteExpired(
        before: Instant,
        limit: Int
    ): Int

    /**
     * Releases an abandoned IN_PROGRESS record so that a subsequent request
     * can safely retry the operation.
     *
     * Implementations must perform this operation atomically.
     */
    fun recoverStale(
        tenantId: UUID,
        key: IdempotencyKey,
        requestHash: String,
        recoveredAt: Instant
    ): Boolean
}