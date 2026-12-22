// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.events

/**
 * Operational metadata associated with an event.
 *
 * Metadata must not contain secrets, authentication tokens, raw credentials,
 * or sensitive business payloads. Business information belongs in the event
 * data object instead.
 */
data class EventMetadata(
    /**
     * Service that originally produced the event.
     *
     * Example: `charging-service`
     */
    val producer: String? = null,

    /**
     * Logical environment in which the event was produced.
     *
     * Example: `production`, `staging`, `development`.
     */
    val environment: String? = null,

    /**
     * Distributed tracing identifier when tracing is enabled.
     */
    val traceId: String? = null,

    /**
     * Distributed tracing span identifier when tracing is enabled.
     */
    val spanId: String? = null,

    /**
     * Number of times this event has been delivered for processing.
     */
    val deliveryAttempt: Int = 1,

    /**
     * Indicates that this event is being replayed from historical data.
     */
    val replayed: Boolean = false,

    /**
     * Optional schema registry subject or equivalent schema identifier.
     */
    val schemaSubject: String? = null,

    /**
     * Optional producer-defined metadata.
     *
     * Values should remain small and non-sensitive because metadata is
     * propagated with the event.
     */
    val attributes: Map<String, String> = emptyMap()
) {

    init {
        require(deliveryAttempt >= 1) {
            "Delivery attempt must be at least 1"
        }

        require(attributes.keys.all { it.isNotBlank() }) {
            "Event metadata attribute keys must not be blank"
        }

        require(attributes.values.all { it.length <= MAX_ATTRIBUTE_VALUE_LENGTH }) {
            "Event metadata attribute values must not exceed $MAX_ATTRIBUTE_VALUE_LENGTH characters"
        }

        require(
            attributes.size <= MAX_ATTRIBUTES
        ) {
            "Event metadata must not contain more than $MAX_ATTRIBUTES attributes"
        }
    }

    fun withAttribute(
        key: String,
        value: String
    ): EventMetadata {
        require(key.isNotBlank()) {
            "Metadata attribute key must not be blank"
        }

        require(value.length <= MAX_ATTRIBUTE_VALUE_LENGTH) {
            "Metadata attribute value must not exceed $MAX_ATTRIBUTE_VALUE_LENGTH characters"
        }

        return copy(
            attributes = attributes + (key to value)
        )
    }

    fun withoutAttribute(key: String): EventMetadata =
        copy(
            attributes = attributes - key
        )

    companion object {
        private const val MAX_ATTRIBUTES = 32
        private const val MAX_ATTRIBUTE_VALUE_LENGTH = 512
    }
}