package com.aifleet.telemetry

import com.aifleet.telemetry.dto.TelemetryRequest
import com.aifleet.telemetry.kafka.TelemetryKafkaProducer
import com.aifleet.telemetry.service.TelemetryDeduplicationService
import com.aifleet.telemetry.service.TelemetryIngestionService
import com.aifleet.telemetry.service.TelemetryValidationService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.time.Instant
import java.util.UUID
import kotlin.test.assertEquals

class TelemetryIngestionServiceTest {

    @Test
    fun `accepted telemetry is published exactly once`() {
        val producer = mock<TelemetryKafkaProducer>()
        val service = TelemetryIngestionService(
            TelemetryValidationService(),
            TelemetryDeduplicationService(),
            producer
        )

        val request = request()

        assertEquals(
            TelemetryIngestionService.IngestionResult.ACCEPTED,
            service.ingest(request)
        )

        verify(producer, times(1)).publish(any())
    }

    @Test
    fun `duplicate telemetry is not published`() {
        val producer = mock<TelemetryKafkaProducer>()
        val service = TelemetryIngestionService(
            TelemetryValidationService(),
            TelemetryDeduplicationService(),
            producer
        )

        val request = request()

        service.ingest(request)
        assertEquals(
            TelemetryIngestionService.IngestionResult.DUPLICATE,
            service.ingest(request)
        )

        verify(producer, times(1)).publish(any())
    }

    private fun request() = TelemetryRequest(
        eventId = UUID.randomUUID(),
        tenantId = UUID.randomUUID(),
        vehicleId = UUID.randomUUID(),
        timestamp = Instant.now(),
        speedKph = java.math.BigDecimal("35"),
        odometerKm = java.math.BigDecimal("100")
    )
}