package com.aifleet.scheduler.consumer

import com.aifleet.scheduler.service.ScheduleReconciliationService
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class StationStatusConsumer(
    private val reconciliationService: ScheduleReconciliationService,
    private val objectMapper: ObjectMapper,
) {

    @KafkaListener(
        topics = [
            "station.connector.status_changed",
            "station.status.changed",
            "station.unavailable",
        ],
        groupId = "scheduler-service",
    )
    fun consume(record: ConsumerRecord<String, String>) {
        val payload = objectMapper.readTree(record.value())

        val tenantId = uuid(payload, "tenantId")
        val vehicleId = payload.path("vehicleId")
            .asText(null)
            ?.let { runCatching { UUID.fromString(it) }.getOrNull() }
            ?: return

        reconciliationService.reconcileVehicle(
            tenantId = tenantId,
            vehicleId = vehicleId,
            vehicleConnected = payload.path("available").asBoolean(false),
            availablePowerKw = payload.path("availablePowerKw").asDouble(0.0),
        )
    }

    private fun uuid(node: JsonNode, field: String): UUID =
        node.path(field).asText(null)?.let {
            runCatching { UUID.fromString(it) }.getOrNull()
        } ?: throw IllegalArgumentException(
            "Missing or invalid $field"
        )
}