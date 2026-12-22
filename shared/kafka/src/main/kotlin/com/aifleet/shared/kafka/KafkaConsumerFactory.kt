// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.kafka

import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.common.serialization.StringDeserializer
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.DefaultKafkaConsumerFactory
import org.springframework.kafka.listener.ConcurpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63
import org.springframework.kafka.listener.ContainerProperties
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.kafka.support.serializer.JsonDeserializer
import org.springframework.util.backoff.FixedBackOff

/**
 * Creates consistently configured Kafka consumers for the platform.
 */
class KafkaConsumerFactory(
    private val properties: Properties
) {

    fun consumerFactory(): ConsumerFactory<String, Any> {
        val consumerProperties = mutableMapOf<String, Any>(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to properties.bootstrapServers,
            ConsumerConfig.GROUP_ID_CONFIG to properties.groupId,
            ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG to false,
            ConsumerConfig.AUTO_OFFSET_RESET_CONFIG to properties.autoOffsetReset,
            ConsumerConfig.MAX_POLL_RECORDS_CONFIG to properties.maxPollRecords,
            ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG to properties.maxPollIntervalMs,
            ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG to properties.sessionTimeoutMs,
            ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG to properties.heartbeatIntervalMs,
            ConsumerConfig.ISOLATION_LEVEL_CONFIG to "read_committed",
            ConsumerConfig.ENABLE_IDEMPOTENCE_CONFIG to true,
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG to JsonDeserializer::class.java
        )

        val deserializer = JsonDeserializer<Any>().apply {
            addTrustedPackages("com.aifleet.*")
            setUseTypeHeaders(true)
        }

        return DefaultKafkaConsumerFactory(
            consumerProperties,
            StringDeserializer(),
            deserializer
        )
    }

    fun containerFactory(
        errorHandler: DefaultErrorHandler? = null
    ): org.springframework.kafka.config.ConcurpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63<String, Any> {
        val factory =
            org.springframework.kafka.config.ConcurpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63<String, Any>()

        factory.consumerFactory = consumerFactory()

        factory.setConcurrency(properties.concurrency)

        factory.containerProperties.ackMode =
            ContainerProperties.AckMode.MANUAL_IMMEDIATE

        factory.containerProperties.setSyncCommits(true)

        factory.setCommonErrorHandler(
            errorHandler ?: DefaultErrorHandler(
                FixedBackOff(
                    properties.errorBackoffMs,
                    properties.errorMaxAttempts.toLong()
                )
            )
        )

        return factory
    }

    data class Properties(
        val bootstrapServers: String,
        val groupId: String,
        val concurrency: Int = 3,
        val maxPollRecords: Int = 100,
        val maxPollIntervalMs: Int = 300_000,
        val sessionTimeoutMs: Int = 45_000,
        val heartbeatIntervalMs: Int = 15_000,
        val autoOffsetReset: String = "earliest",
        val errorBackoffMs: Long = 1_000L,
        val errorMaxAttempts: Int = 3
    ) {
        init {
            require(bootstrapServers.isNotBlank())
            require(groupId.isNotBlank())
            require(concurrency > 0)
            require(maxPollRecords > 0)
            require(maxPollIntervalMs > heartbeatIntervalMs)
            require(sessionTimeoutMs > heartbeatIntervalMs)
            require(errorBackoffMs >= 0)
            require(errorMaxAttempts >= 0)
            require(autoOffsetReset in setOf("earliest", "latest", "none"))
        }
    }
}