package com.aifleet.telemetry

import com.aifleet.telemetry.domain.VehicleTelemetry
import com.aifleet.telemetry.service.TelemetryValidationService
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlin.test.assertFailsWith

class TelemetryValidationServiceTest {

    private val service = TelemetryValidationService()

    @Test
    fun `valid telemetry passes validation`() {
        service.validate(
            VehicleTelemetry(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                Instant.now(),
                BigDecimal("20"),
                BigDecimal("70"),
                BigDecimal("30"),
                BigDecimal("100")
            )
        )
    }

    @Test
    fun `future telemetry is rejected`() {
        val telemetry = VehicleTelemetry(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            Instant.now().plus(10, ChronoUnit.MINUTES),
            null,
            null,
            null,
            null
        )

        assertFailsWith<IllegalArgumentException> {
            service.validate(telemetry)
        }
    }
}