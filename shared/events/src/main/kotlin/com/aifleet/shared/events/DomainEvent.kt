// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.events

import java.time.Instant
import java.util.UUID

/**
 * Base contract for all domain events published by the AI Fleet Charging
 * Network.
 *
 * Domain events represent facts that have already occurred. They must not
 * contain commands or instructions to another service.
 *
 * The event contract intentionally keeps the payload generic so individual
 * bounded contexts can define strongly typed event data without coupling this
 * shared module to every domain model.
 */
interface DomainEvent<T : Any> {

    /**
     * Globally unique identifier for this event instance.
     */
    val eventId: UUID

    /**
     * Stable event type identifier.
     *
     * Example:
     * `charging.session.created`
     */
    val eventType: String

    /**
     * Semantic version of this event contract.
     */
    val eventVersion: EventVersion

    /**
     * Time at which the business event occurred.
     */
    val occurredAt: Instant

    /**
     * Tenant owning the aggregate associated with this event.
     */
    val tenantId: UUID

    /**
     * Aggregate identity associated with the event.
     */
    val aggregate: AggregateReference

    /**
     * Correlation identifier used to connect all events belonging to one
     * distributed business operation.
     */
    val correlationId: UUID

    /**
     * Identifier of the event or command that caused this event.
     *
     * Null is valid for root events that have no preceding causation event.
     */
    val causationId: UUID?

    /**
     * Event-specific business payload.
     */
    val data: T

    /**
     * Event metadata that is operational rather than business-domain data.
     */
    val metadata: EventMetadata
}

/**
 * Identifies the domain aggregate represented by an event.
 */
data class AggregateReference(
    val type: String,
    val id: UUID
) {
    init {
        require(type.isNotBlank()) {
            "Aggregate type must not be blank"
        }
    }
}