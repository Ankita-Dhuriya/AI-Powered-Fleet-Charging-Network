// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.events

import java.time.Instant
import java.util.UUID

/**
 * Transport-independent representation of a domain event.
 *
 * The envelope is deliberately separated from the event payload so Kafka,
 * HTTP, tests, replay tooling and other transports can use the same canonical
 * event representation.
 */
data class EventEnvelope<T : Any>(
    val eventId: UUID,
    val eventType: String,
    val eventVersion: EventVersion,
    val occurredAt: Instant,
    val tenantId: UUID,
    val aggregate: AggregateReference,
    val correlationId: UUID,
    val causationId: UUID?,
    val data: T,
    val metadata: EventMetadata = EventMetadata()
) {

    init {
        require(eventType.isNotBlank()) {
            "Event type must not be blank"
        }

        require(eventType.matches(EVENT_TYPE_PATTERN)) {
            "Event type must contain only lowercase letters, digits, dots, underscores, or hyphens: $eventType"
        }
    }

    /**
     * Converts a domain-event implementation into the canonical transport
     * envelope.
     */
    companion object {

        private val EVENT_TYPE_PATTERN =
            Regex("^[a-z0-9][a-z0-9._-]{1,254}$")

        fun <T : Any> from(event: DomainEvent<T>): EventEnvelope<T> =
            EventEnvelope(
                eventId = event.eventId,
                eventType = event.eventType,
                eventVersion = event.eventVersion,
                occurredAt = event.occurredAt,
                tenantId = event.tenantId,
                aggregate = event.aggregate,
                correlationId = event.correlationId,
                causationId = event.causationId,
                data = event.data,
                metadata = event.metadata
            )

        fun <T : Any> create(
            eventType: String,
            eventVersion: EventVersion,
            tenantId: UUID,
            aggregate: AggregateReference,
            data: T,
            correlationId: UUID = UUID.randomUUID(),
            causationId: UUID? = null,
            occurredAt: Instant = Instant.now(),
            metadata: EventMetadata = EventMetadata()
        ): EventEnvelope<T> =
            EventEnvelope(
                eventId = UUID.randomUUID(),
                eventType = eventType,
                eventVersion = eventVersion,
                occurredAt = occurredAt,
                tenantId = tenantId,
                aggregate = aggregate,
                correlationId = correlationId,
                causationId = causationId,
                data = data,
                metadata = metadata
            )
    }

    /**
     * Creates a copy representing a newly published event while preserving
     * the business payload and distributed-tracing relationship.
     *
     * This is useful when an application needs to enrich transport metadata
     * before publishing.
     */
    fun withMetadata(metadata: EventMetadata): EventEnvelope<T> =
        copy(metadata = metadata)

    /**
     * Returns a new envelope with a new correlation identifier.
     *
     * This should be used deliberately because changing correlation breaks
     * the distributed trace relationship with the original operation.
     */
    fun withCorrelationId(correlationId: UUID): EventEnvelope<T> =
        copy(correlationId = correlationId)

    /**
     * Returns a representation suitable for event replay where the original
     * event identity and occurred-at timestamp remain immutable.
     */
    fun forReplay(
        replayCorrelationId: UUID = UUID.randomUUID(),
        replayMetadata: EventMetadata = metadata.copy(
            replayed = true
        )
    ): EventEnvelope<T> =
        copy(
            correlationId = replayCorrelationId,
            metadata = replayMetadata
        )
}