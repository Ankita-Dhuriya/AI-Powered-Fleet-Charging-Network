package com.aifleet.analytics

import com.aifleet.analytics.repository.AnalyticsRepository
import com.aifleet.analytics.service.FleetAnalyticsService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.util.UUID
import kotlin.test.assertEquals

class FleetAnalyticsServiceTest {

    @Test
    fun `fleet utilization is calculated from repository totals`() {
        val repository = mock<AnalyticsRepository>()

        whenever(repository.fleetSummary(any(), any()))
            .thenReturn(
                AnalyticsRepository.FleetSummary(
                    vehicleCount = 10,
                    activeVehicleCount = 7
                )
            )

        val fleetId = UUID.randomUUID()
        val result = FleetAnalyticsService(repository)
            .summary(UUID.randomUUID(), fleetId)

        assertEquals(10, result.vehicleCount)
        assertEquals(7, result.activeVehicleCount)
        assertEquals(0.7, result.utilizationRatio)
    }

    @Test
    fun `empty fleet has zero utilization`() {
        val repository = mock<AnalyticsRepository>()

        whenever(repository.fleetSummary(any(), any()))
            .thenReturn(AnalyticsRepository.FleetSummary(0, 0))

        val result = FleetAnalyticsService(repository)
            .summary(UUID.randomUUID(), UUID.randomUUID())

        assertEquals(0.0, result.utilizationRatio)
    }
}