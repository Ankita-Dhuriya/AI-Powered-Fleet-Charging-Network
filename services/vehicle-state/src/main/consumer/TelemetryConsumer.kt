package com.aifleet.state.consumer

import com.aifleet.state.service.StateProjectionService
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class TelemetryConsumer(
    private val objectMapper: ObjectMapper,
    private val projectionService: StateProjectionService
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        topics = ["\${kafka.topics.vehicle-telemetry:vehicle.telemetry}"],
        groupId = "\${spring.kafka.consumer.group-id:vehicle-state}"
    )
    fun consume(payload: String) {
        try {
            val root = objectMapper.readTree(payload)

            val envelope = objectMapper.treeToValue(
                rootToEnvelope(root),
                StateProjectionService.TelemetryEnvelope::class.java
            )

            val result = projectionService.project(envelope)

            log.debug("Telemetry projected result={}", result)
        } catch (ex: Exception) {
            log.error("Failed to process vehicle telemetry", ex)
            throw ex
        }
    }

    private fun rootToEnvelope(root: JsonNode): JsonNode {
        val data = root.get("data")
        return objectMapper.createObjectNode()
            .set<JsonNode>("eventId", root.get("eventId"))
            .set<JsonNode>("tenantId", root.get("tenantId"))
            .set<JsonNode>("vehicleId", root.get("aggregate").get("id"))
            .set<JsonNode>("timestamp", root.get("occurredAt"))
            .set<JsonNode>("data", data)
    }
}