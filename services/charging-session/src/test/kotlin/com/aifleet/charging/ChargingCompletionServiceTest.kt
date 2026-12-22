package com.aifleet.charging

import com.aifleet.charging.domain.*
import com.aifleet.charging.repository.ChargingSessionRepository
import com.aifleet.charging.service.ChargingCompletionService
import com.aifleet.charging.state.ChargingStateMachine
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.math.BigDecimal

class ChargingCompletionServiceTest {

    private val repository =
        mock<ChargingSessionRepository>()

    private val service = ChargingCompletionService(
        repository,
        ChargingStateMachine(),
    )

    @Test
    fun `completes completing session`() {
        val session = ChargingSession(
            id = "session-1",
            tenantId = "tenant-1",
            vehicleId = "vehicle-1",
            stationId = "station-1",
            connectorId = "connector-1",
            requestedEnergyKwh = BigDecimal("100"),
            status = ChargingSessionStatus.COMPLETING,
        )

        whenever(
            repository.findByTenantIdAndId(
                "tenant-1",
                "session-1",
            ),
        ).thenReturn(session)

        service.complete(
            "tenant-1",
            "session-1",
            BigDecimal("98.5"),
            BigDecimal("90"),
        )

        assertEquals(
            ChargingSessionStatus.COMPLETED,
            session.status,
        )
        assertEquals(
            BigDecimal("98.5"),
            session.deliveredEnergyKwh,
        )
        verify(repository).save(session)
    }
}