package com.aifleet.analytics

import com.aifleet.analytics.repository.AnalyticsRepository
import com.aifleet.analytics.service.CostAnalyticsService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import kotlin.test.assertEquals

class CostAnalyticsServiceTest {

    @Test
    fun `charging cost is returned from repository`() {
        val repository = mock<AnalyticsRepository>()

        whenever(repository.chargingCost(any(), any(), any()))
            .thenReturn(
                AnalyticsRepository.CostSummary(
                    BigDecimal("1250.50")
                )
            )

        val result = CostAnalyticsService(repository).summary(
            UUID.randomUUID(),
            Instant.parse("2026-01-01T00:00:00Z"),
            Instant.parse("2026-01-02T00:00:00Z")
        )

        assertEquals(BigDecimal("1250.50"), result.totalChargingCost)
        verify(repository).chargingCost(any(), any(), any())
    }
}