// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.kafka

import org.apache.kafka.clients.consumer.ConsumerRecord
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.Message
import org.springframework.messaging.support.MessageBuilder
import java.nio.charset.StandardCharsets

/**
 * Publishes messages that exhausted their retry policy to a deterministic
 * dead-letter topic.
 *
 * The original topic/partition/offset and failure information are propagated
 * as headers so operators can diagnose and replay failed messages.
 */
class DeadLetterPublisher(
    private val kafkaTemplate: KafkaTemplate<String, Any>,
    private val topicConfig: KafkaTopicConfig,
    private val producerFactory: KafkaProducerFactory
) {

    private val logger = LoggerFactory.getLogger(DeadLetterPublisher::class.java)

    fun publish(
        record: ConsumerRecord<String, Any>,
        exception: Throwable,
        retryAttempt: Int
    ) {
        val destination = topicConfig.deadLetterTopic(record.topic())

        val message = MessageBuilder
            .withPayload(record.value())
            .setHeader(KafkaHeaders.TOPIC, destination)
            .setHeader(KafkaHeaders.KEY, record.key())
            .setHeader(KafkaHeaders.NATIVE_HEADERS, producerFactory.headers(
                KafkaHeadersConfig.deadLetterHeaders(
                    record = record,
                    exception = exception,
                    retryAttempt = retryAttempt
                )
            ))
            .build()

        kafkaTemplate.send(message).whenComplete { result, sendException ->
            if (sendException != null) {
                logger.error(
                    "Failed to publish Kafka message to dead-letter topic: " +
                        "topic={}, partition={}, offset={}, dlqTopic={}",
                    record.topic(),
                    record.partition(),
                    record.offset(),
                    destination,
                    sendException
                )
            } else {
                logger.warn(
                    "Kafka message moved to dead-letter topic: sourceTopic={}, " +
                        "partition={}, offset={}, dlqTopic={}, retryAttempt={}",
                    record.topic(),
                    record.partition(),
                    record.offset(),
                    destination,
                    retryAttempt
                )
            }
        }
    }
}

/**
 * Internal header construction kept separate from transport-specific
 * publishing logic.
 */
private object KafkaHeadersConfig {

    fun deadLetterHeaders(
        record: ConsumerRecord<String, Any>,
        exception: Throwable,
        retryAttempt: Int
    ): Map<String, String> =
        mapOf(
            KafkaHeaders.ORIGINAL_TOPIC to record.topic(),
            KafkaHeaders.ORIGINAL_PARTITION to record.partition().toString(),
            KafkaHeaders.ORIGINAL_OFFSET to record.offset().toString(),
            KafkaHeaders.RECEIVED_TIMESTAMP to record.timestamp().toString(),
            "x-dead-letter-reason" to (
                exception.message
                    ?.take(512)
                    ?: exception::class.java.simpleName
                ),
            "x-dead-letter-exception" to exception::class.java.name,
            "x-retry-attempt" to retryAttempt.toString()
        )
}