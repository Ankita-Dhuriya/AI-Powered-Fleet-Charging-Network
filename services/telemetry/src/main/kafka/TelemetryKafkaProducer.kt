package com.aifleet.telemetry.kafka

import com.aifleet.telemetry.domain.VehicleTelemetry
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component

@Component
class TelemetryKafkaProducer(
    private val kafkaTemplate: KafkaTemplate<String, String>,
    private val objectMapper: ObjectMapper,
    @Value("\${kafka.topics.vehicle-telemetry:vehicle.telemetry}") private val topic: String
) {
    fun publish(telemetry: VehicleTelemetry) {
        val envelope = mapOf(
            "eventId" to telemetry.eventId,
            "eventType" to "vehicle.telemetry",
            "eventVersion" to 1,
            "occurredAt" to telemetry.timestamp,
            "tenantId" to telemetry.tenantId,
            "aggregate" to mapOf(
                "type" to "vehicle",
                "id" to telemetry.vehicleId
            ),
            "correlationId" to telemetry.eventId,
            "data" to telemetry
        )

        val payload = objectMapper.writeValueAsString(envelope)

        kafkaTemplate.send(topic, telemetry.vehicleId.toString(), payload)
    }
}