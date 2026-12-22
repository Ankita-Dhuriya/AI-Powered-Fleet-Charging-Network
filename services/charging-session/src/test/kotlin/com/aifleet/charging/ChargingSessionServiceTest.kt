package com.aifleet.charging

import com.aifleet.charging.domain.ChargingSession
import com.aifleet.charging.repository.ChargingSessionRepository
import com.aifleet.charging.service.ChargingSessionService
import com.aifleet.charging.state.ChargingStateMachine
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.math.BigDecimal

class ChargingSessionServiceTest {

    private val repository =
        mock<ChargingSessionRepository>()

    private val service = ChargingSessionService(
        repository,
        ChargingStateMachine(),
    )

    @Test
    fun `creates charging session`() {
        whenever(repository.save(any<ChargingSession>()))
            .thenAnswer { it.arguments[0] as ChargingSession }

        val result = service.create(
            tenantId = "tenant-1",
            vehicleId = "vehicle-1",
            stationId = "station-1",
            connectorId = "connector-1",
            requestedEnergyKwh = BigDecimal("120"),
            targetSocPercent = BigDecimal("90"),
            initialSocPercent = BigDecimal("40"),
        )

        assertEquals(
            BigDecimal("120"),
            result.requestedEnergyKwh,
        )
    }
}