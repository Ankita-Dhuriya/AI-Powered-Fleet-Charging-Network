// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.kafka

/**
 * Central topic naming convention.
 *
 * Topic names remain explicit instead of being dynamically generated from
 * arbitrary user input.
 */
class KafkaTopicConfig(
    private val environment: String,
    private val prefix: String = "aifleet"
) {

    init {
        require(environment.matches(NAME_PATTERN)) {
            "Invalid Kafka environment name"
        }

        require(prefix.matches(NAME_PATTERN)) {
            "Invalid Kafka topic prefix"
        }
    }

    fun topic(domain: String, event: String): String {
        validateName(domain)
        validateName(event)

        return "$prefix.$environment.$domain.$event"
    }

    fun deadLetterTopic(sourceTopic: String): String {
        require(sourceTopic.isNotBlank()) {
            "Source topic must not be blank"
        }

        return "$sourceTopic.dlq"
    }

    fun retryTopic(
        sourceTopic: String,
        retryAttempt: Int
    ): String {
        require(sourceTopic.isNotBlank())
        require(retryAttempt >= 1)

        return "$sourceTopic.retry.$retryAttempt"
    }

    fun charging(event: String): String =
        topic("charging", event)

    fun energy(event: String): String =
        topic("energy", event)

    fun forecasting(event: String): String =
        topic("forecasting", event)

    fun optimization(event: String): String =
        topic("optimization", event)

    fun notification(event: String): String =
        topic("notification", event)

    fun station(event: String): String =
        topic("station", event)

    fun vehicle(event: String): String =
        topic("vehicle", event)

    private fun validateName(value: String) {
        require(value.matches(NAME_PATTERN)) {
            "Invalid Kafka topic component: $value"
        }
    }

    companion object {
        private val NAME_PATTERN =
            Regex("^[a-z0-9][a-z0-9._-]{0,99}$")
    }
}