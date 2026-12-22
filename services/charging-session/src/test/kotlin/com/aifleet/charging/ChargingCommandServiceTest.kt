package com.aifleet.charging

import com.aifleet.charging.adapter.ChargingStationClient
import com.aifleet.charging.adapter.ChargingStationResult
import com.aifleet.charging.domain.*
import com.aifleet.charging.repository.ChargingSessionRepository
import com.aifleet.charging.service.ChargingCommandService
import com.aifleet.charging.state.ChargingStateMachine
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.util.Optional

class ChargingCommandServiceTest {

    private val repository =
        mock<ChargingSessionRepository>()

    private val client =
        mock<ChargingStationClient>()

    private val service = ChargingCommandService(
        repository,
        ChargingStateMachine(),
        client,
    )

    @Test
    fun `starts accepted charging session`() {
        val session = ChargingSession(
            id = "session-1",
            tenantId = "tenant-1",
            vehicleId = "vehicle-1",
            stationId = "station-1",
            connectorId = "connector-1",
            requestedEnergyKwh = BigDecimal("100"),
        )

        whenever(
            repository.findByTenantIdAndId(
                "tenant-1",
                "session-1",
            ),
        ).thenReturn(session)

        whenever(
            client.start(
                eq("station-1"),
                eq("connector-1"),
                any(),
            ),
        ).thenReturn(
            ChargingStationResult(
                accepted = true,
                actualPowerKw = BigDecimal("100"),
            ),
        )

        whenever(repository.save(any<ChargingSession>()))
            .thenAnswer { it.arguments[0] as ChargingSession }

        val result = service.execute(
            "tenant-1",
            ChargingCommand(
                sessionId = "session-1",
                commandId = "cmd-1",
                type = ChargingCommandType.START,
                requestedPowerKw = BigDecimal("100"),
            ),
        )

        assertEquals(
            ChargingSessionStatus.CHARGING,
            result.status,
        )
    }
}