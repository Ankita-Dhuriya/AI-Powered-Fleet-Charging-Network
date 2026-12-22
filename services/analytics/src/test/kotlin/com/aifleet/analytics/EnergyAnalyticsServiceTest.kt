package com.aifleet.analytics

import com.aifleet.analytics.repository.AnalyticsRepository
import com.aifleet.analytics.service.EnergyAnalyticsService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class EnergyAnalyticsServiceTest {

    @Test
    fun `average session energy is calculated`() {
        val repository = mock<AnalyticsRepository>()

        whenever(repository.energy(any(), any(), any()))
            .thenReturn(
                AnalyticsRepository.EnergySummary(
                    BigDecimal("100"),
                    4
                )
            )

        val result = EnergyAnalyticsService(repository).summary(
            UUID.randomUUID(),
            Instant.parse("2026-01-01T00:00:00Z"),
            Instant.parse("2026-01-02T00:00:00Z")
        )

        assertEquals(BigDecimal("100"), result.energyKwh)
        assertEquals(BigDecimal("25.0000"), result.averageSessionEnergyKwh)
    }

    @Test
    fun `invalid time range is rejected`() {
        val repository = mock<AnalyticsRepository>()

        assertFailsWith<IllegalArgumentException> {
            EnergyAnalyticsService(repository).summary(
                UUID.randomUUID(),
                Instant.parse("2026-01-02T00:00:00Z"),
                Instant.parse("2026-01-01T00:00:00Z")
            )
        }

        verifyNoInteractions(repository)
    }
}