// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.idempotency

import com.aifleet.shared.errors.ConflictException
import com.aifleet.shared.errors.ErrorCode
import org.slf4j.LoggerFactory
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * Application-level idempotency coordinator.
 *
 * The service is deliberately persistence-agnostic. Database-specific
 * transaction and locking behavior belongs in IdempotencyRepository.
 *
 * Typical usage:
 *
 *     val result = idempotencyService.execute(
 *         tenantId = tenantId,
 *         key = idempotencyKey,
 *         requestHash = requestHash,
 *         operation = { perpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63() },
 *         responseSerializer = { response -> serialize(response) }
 *     )
 *
 * Only the request that acquires the record executes the operation.
 * Subsequent successful requests replay the persisted response.
 */
class IdempotencyService(
    private val repository: IdempotencyRepository,
    private val clock: Clock = Clock.systemUTC(),
    private val configuration: Configuration = Configuration()
) {

    private val logger = LoggerFactory.getLogger(IdempotencyService::class.java)

    init {
        require(configuration.retention.isPositive) {
            "Idempotency retention must be positive"
        }

        require(configuration.staleAfter.isPositive) {
            "Idempotency stale-after duration must be positive"
        }

        require(configuration.maxRequestHashLength > 0) {
            "Maximum request hash length must be positive"
        }
    }

    /**
     * Executes an operation exactly once for a tenant/key/fingerprint tuple
     * while allowing completed results to be replayed.
     *
     * @param operation business operation executed only by the owner;
     * @param responseSerializer converts the successful response into the
     *        persisted representation.
     */
    fun <T : Any> execute(
        tenantId: UUID,
        key: IdempotencyKey,
        requestHash: String,
        operation: () -> T,
        responseSerializer: (T) -> StoredResponse
    ): ExecutionResult<T> {

        validateRequestHash(requestHash)

        val now = clock.instant()
        val expiresAt = now.plus(configuration.retention)

        val acquisition = repository.acquire(
            tenantId = tenantId,
            key = key,
            requestHash = requestHash,
            now = now,
            expiresAt = expiresAt
        )

        return when (acquisition) {
            is IdempotencyAcquisition.Acquired -> {
                executeOwnedOperation(
                    tenantId = tenantId,
                    key = key,
                    requestHash = requestHash,
                    operation = operation,
                    responseSerializer = responseSerializer
                )
            }

            is IdempotencyAcquisition.Replay -> {
                verifyRequestFingerprint(
                    existing = acquisition.record,
                    requestedHash = requestHash
                )

                logger.debug(
                    "Replaying idempotent response: tenantId={}, key={}",
                    tenantId,
                    key
                )

                @Suppress("UNCHECKED_CAST")
                ExecutionResult.Replayed(
                    record = acquisition.record
                ) as ExecutionResult<T>
            }

            is IdempotencyAcquisition.InProgress -> {
                verifyRequestFingerprint(
                    existing = acquisition.record,
                    requestedHash = requestHash
                )

                if (acquisition.record.isStale(
                        now = now,
                        staleAfter = configuration.staleAfter
                    )
                ) {
                    val recovered = repository.recoverStale(
                        tenantId = tenantId,
                        key = key,
                        requestHash = requestHash,
                        recoveredAt = now
                    )

                    if (recovered) {
                        return execute(
                            tenantId = tenantId,
                            key = key,
                            requestHash = requestHash,
                            operation = operation,
                            responseSerializer = responseSerializer
                        )
                    }
                }

                throw ConflictException(
                    message = "An operation with this idempotency key is already in progress.",
                    errorCode = ErrorCode.CONFLICT,
                    details = mapOf(
                        "idempotencyKey" to key.value,
                        "status" to acquisition.record.status.name
                    )
                )
            }
        }
    }

    /**
     * Explicitly marks an operation as successfully completed.
     *
     * This method is useful when the caller owns execution but the business
     * workflow is split across multiple application layers.
     */
    fun complete(
        tenantId: UUID,
        key: IdempotencyKey,
        requestHash: String,
        response: StoredResponse
    ): IdempotencyRecord {
        validateRequestHash(requestHash)
        validateResponse(response)

        return repository.complete(
            tenantId = tenantId,
            key = key,
            requestHash = requestHash,
            responseStatus = response.status,
            responseBody = response.body,
            responseContentType = response.contentType,
            completedAt = clock.instant()
        ) ?: throw OwnershipLostException(
            tenantId = tenantId,
            key = key
        )
    }

    /**
     * Explicitly marks an operation as failed.
     *
     * Failure records allow callers to make a deliberate decision about
     * retry behavior instead of accidentally executing the same operation
     * concurrently.
     */
    fun fail(
        tenantId: UUID,
        key: IdempotencyKey,
        requestHash: String,
        errorCode: String,
        errorMessage: String
    ): IdempotencyRecord {
        validateRequestHash(requestHash)

        require(errorCode.isNotBlank()) {
            "Error code must not be blank"
        }

        require(errorMessage.isNotBlank()) {
            "Error message must not be blank"
        }

        val safeMessage = errorMessage.take(MAX_PERSISTED_ERROR_MESSAGE_LENGTH)

        return repository.fail(
            tenantId = tenantId,
            key = key,
            requestHash = requestHash,
            errorCode = errorCode,
            errorMessage = safeMessage,
            failedAt = clock.instant()
        ) ?: throw OwnershipLostException(
            tenantId = tenantId,
            key = key
        )
    }

    /**
     * Removes expired records. Intended for scheduled maintenance.
     */
    fun purgeExpired(limit: Int = configuration.cleanupBatchSize): Int {
        require(limit in 1..configuration.maxCleanupBatchSize) {
            "Cleanup limit must be between 1 and ${configuration.maxCleanupBatchSize}"
        }

        return repository.deleteExpired(
            before = clock.instant(),
            limit = limit
        )
    }

    private fun <T : Any> executeOwnedOperation(
        tenantId: UUID,
        key: IdempotencyKey,
        requestHash: String,
        operation: () -> T,
        responseSerializer: (T) -> StoredResponse
    ): ExecutionResult<T> {

        return try {
            val result = operation()
            val response = responseSerializer(result)

            validateResponse(response)

            repository.complete(
                tenantId = tenantId,
                key = key,
                requestHash = requestHash,
                responseStatus = response.status,
                responseBody = response.body,
                responseContentType = response.contentType,
                completedAt = clock.instant()
            ) ?: throw OwnershipLostException(
                tenantId = tenantId,
                key = key
            )

            ExecutionResult.Executed(
                value = result,
                response = response
            )
        } catch (exception: OwnershipLostException) {
            throw exception
        } catch (exception: Exception) {
            handleOperationFailure(
                tenantId = tenantId,
                key = key,
                requestHash = requestHash,
                exception = exception
            )
        }
    }

    private fun <T : Any> handleOperationFailure(
        tenantId: UUID,
        key: IdempotencyKey,
        requestHash: String,
        exception: Exception
    ): Nothing {
        val errorCode: String
        val errorMessage: String

        if (exception is com.aifleet.shared.errors.DomainException) {
            errorCode = exception.errorCode.value
            errorMessage = exception.message
        } else {
            errorCode = ErrorCode.INTERNAL_ERROR.value
            errorMessage = ErrorCode.INTERNAL_ERROR.defaultMessage

            logger.error(
                "Unexpected idempotent operation failure: tenantId={}, key={}",
                tenantId,
                key,
                exception
            )
        }

        repository.fail(
            tenantId = tenantId,
            key = key,
            requestHash = requestHash,
            errorCode = errorCode,
            errorMessage = errorMessage.take(MAX_PERSISTED_ERROR_MESSAGE_LENGTH),
            failedAt = clock.instant()
        )

        throw exception
    }

    private fun verifyRequestFingerprint(
        existing: IdempotencyRecord,
        requestedHash: String
    ) {
        if (existing.requestHash != requestedHash) {
            throw ConflictException(
                message = "The idempotency key was already used with a different request.",
                errorCode = ErrorCode.IDEMPOTENCY_CONFLICT,
                details = mapOf(
                    "idempotencyKey" to existing.key.value
                )
            )
        }
    }

    private fun validateRequestHash(requestHash: String) {
        require(requestHash.isNotBlank()) {
            "Request hash must not be blank"
        }

        require(requestHash.length <= configuration.maxRequestHashLength) {
            "Request hash exceeds the configured maximum length"
        }
    }

    private fun validateResponse(response: StoredResponse) {
        require(response.status in MIN_HTTP_STATUS..MAX_HTTP_STATUS) {
            "Invalid HTTP response status: ${response.status}"
        }

        require(
            response.body == null ||
                response.body.length <= configuration.maxResponseBodyLength
        ) {
            "Idempotency response body exceeds the configured maximum length"
        }
    }

    data class Configuration(
        val retention: Duration = Duration.ofHours(24),
        val staleAfter: Duration = Duration.ofMinutes(5),
        val cleanupBatchSize: Int = 1_000,
        val maxCleanupBatchSize: Int = 10_000,
        val maxRequestHashLength: Int = 128,
        val maxResponseBodyLength: Int = 1_048_576
    )

    data class StoredResponse(
        val status: Int,
        val body: String?,
        val contentType: String? = "application/json"
    ) {
        init {
            require(status in MIN_HTTP_STATUS..MAX_HTTP_STATUS) {
                "Invalid HTTP response status: $status"
            }

            if (contentType != null) {
                require(contentType.length <= MAX_CONTENT_TYPE_LENGTH) {
                    "Content type is too long"
                }
            }
        }

        companion object {
            private const val MAX_CONTENT_TYPE_LENGTH = 255
        }
    }

    sealed interface ExecutionResult<out T : Any> {

        /**
         * The current request owned and executed the operation.
         */
        data class Executed<T : Any>(
            val value: T,
            val response: StoredResponse
        ) : ExecutionResult<T>

        /**
         * The operation was previously completed and the stored response can
         * be replayed.
         */
        data class Replayed(
            val record: IdempotencyRecord
        ) : ExecutionResult<Nothing>
    }

    class OwnershipLostException(
        tenantId: UUID,
        key: IdempotencyKey
    ) : IllegalStateException(
        "Idempotency ownership was lost for tenant=$tenantId, key=$key"
    )

    companion object {
        private const val MIN_HTTP_STATUS = 100
        private const val MAX_HTTP_STATUS = 599
        private const val MAX_PERSISTED_ERROR_MESSAGE_LENGTH = 500
    }
}