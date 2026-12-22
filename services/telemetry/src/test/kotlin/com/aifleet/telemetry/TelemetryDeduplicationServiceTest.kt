package com.aifleet.telemetry

import com.aifleet.telemetry.service.TelemetryDeduplicationService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.UUID

class TelemetryDeduplicationServiceTest {

    @Test
    fun `first event is accepted and duplicate is rejected`() {
        val service = TelemetryDeduplicationService()
        val id = UUID.randomUUID()

        assertTrue(service.markIfNew(id))
        assertFalse(service.markIfNew(id))
    }

    @Test
    fun `different events are independently accepted`() {
        val service = TelemetryDeduplicationService()

        assertTrue(service.markIfNew(UUID.randomUUID()))
        assertTrue(service.markIfNew(UUID.randomUUID()))
    }
}