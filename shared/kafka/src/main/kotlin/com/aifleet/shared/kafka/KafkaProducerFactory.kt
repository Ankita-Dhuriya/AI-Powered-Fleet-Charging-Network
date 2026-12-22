// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.kafka

import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.common.serialization.StringSerializer
import org.springframework.kafka.core.DefaultKafkaProducerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.serializer.JsonSerializer

/**
 * Creates platform-standard Kafka producers.
 *
 * Producers use idempotence and all acknowledgements to minimize the risk of
 * message loss and duplicate broker-side writes.
 */
class KafkaProducerFactory(
    private val properties: Properties
) {

    fun producerFactory(): DefaultKafkaProducerFactory<String, Any> {
        val producerProperties = mutableMapOf<String, Any>(
            ProducerConfig.BOOTSTRAP_SERVERS_CONFIG to properties.bootstrapServers,
            ProducerConfig.ACKS_CONFIG to "all",
            ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG to true,
            ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION to 5,
            ProducerConfig.RETRIES_CONFIG to properties.retries,
            ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG to properties.deliveryTimeoutMs,
            ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG to properties.requestTimeoutMs,
            ProducerConfig.LINGER_MS_CONFIG to properties.lingerMs,
            ProducerConfig.BATCH_SIZE_CONFIG to properties.batchSize,
            ProducerConfig.COMPRESSION_TYPE_CONFIG to properties.compressionType,
            ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG to StringSerializer::class.java,
            ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG to JsonSerializer::class.java
        )

        return DefaultKafkaProducerFactory(
            producerProperties,
            StringSerializer(),
            JsonSerializer()
        )
    }

    fun kafkaTemplate(): KafkaTemplate<String, Any> =
        KafkaTemplate(producerFactory())

    /**
     * Converts platform headers into Spring Kafka native headers.
     */
    fun headers(
        values: Map<String, String>
    ): org.apache.kafka.common.header.Headers {
        val headers = org.apache.kafka.common.header.internals.RecordHeaders()

        values.forEach { (key, value) ->
            headers.add(
                key,
                value.toByteArray(Charsets.UTF_8)
            )
        }

        return headers
    }

    data class Properties(
        val bootstrapServers: String,
        val retries: Int = 10,
        val deliveryTimeoutMs: Int = 120_000,
        val requestTimeoutMs: Int = 30_000,
        val lingerMs: Int = 5,
        val batchSize: Int = 65_536,
        val compressionType: String = "lz4"
    ) {
        init {
            require(bootstrapServers.isNotBlank())
            require(retries >= 0)
            require(deliveryTimeoutMs > requestTimeoutMs)
            require(requestTimeoutMs > 0)
            require(lingerMs >= 0)
            require(batchSize > 0)
            require(compressionType in setOf("none", "gzip", "snappy", "lz4", "zstd"))
        }
    }
}