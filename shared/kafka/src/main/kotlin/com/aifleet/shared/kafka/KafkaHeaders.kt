// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.kafka

/**
 * Canonical Kafka header names used by the platform.
 *
 * Header names are part of the inter-service messaging contract and should
 * not be changed casually.
 */
object KafkaHeaders {

    const val EVENT_ID = "x-event-id"
    const val EVENT_TYPE = "x-event-type"
    const val EVENT_VERSION = "x-event-version"

    const val TENANT_ID = "x-tenant-id"
    const val AGGREGATE_TYPE = "x-aggregate-type"
    const val AGGREGATE_ID = "x-aggregate-id"

    const val CORRELATION_ID = "x-correlation-id"
    const val CAUSATION_ID = "x-causation-id"

    const val TRACE_ID = "x-trace-id"
    const val SPAN_ID = "x-span-id"

    const val PRODUCER = "x-producer"
    const val ENVIRONMENT = "x-environment"

    const val IDEMPOTENCY_KEY = "x-idempotency-key"

    const val RETRY_ATTEMPT = "x-retry-attempt"
    const val ORIGINAL_TOPIC = "x-original-topic"
    const val ORIGINAL_PARTITION = "x-original-partition"
    const val ORIGINAL_OFFSET = "x-original-offset"
    const val RECEIVED_TIMESTAMP = "x-received-timestamp"

    const val CONTENT_TYPE = "content-type"

    private val RESERVED_HEADERS = setOf(
        EVENT_ID,
        EVENT_TYPE,
        EVENT_VERSION,
        TENANT_ID,
        AGGREGATE_TYPE,
        AGGREGATE_ID,
        CORRELATION_ID,
        CAUSATION_ID,
        TRACE_ID,
        SPAN_ID,
        PRODUCER,
        ENVIRONMENT,
        IDEMPOTENCY_KEY,
        RETRY_ATTEMPT,
        ORIGINAL_TOPIC,
        ORIGINAL_PARTITION,
        ORIGINAL_OFFSET,
        RECEIVED_TIMESTAMP,
        CONTENT_TYPE
    )

    fun isReserved(name: String): Boolean =
        name in RESERVED_HEADERS
}