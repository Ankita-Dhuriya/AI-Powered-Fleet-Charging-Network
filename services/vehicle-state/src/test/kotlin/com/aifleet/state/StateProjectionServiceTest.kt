// TODO: Generate the complete implementation for this source file.


package com.aifleet.state

import com.aifleet.state.service.StateProjectionService
import com.aifleet.state.service.VehicleStateService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import kotlin.test.assertEquals

class StateProjectionServiceTest {

    @Test
    fun `telemetry is converted into vehicle state`() {
        val service = mock<VehicleStateService>()
        whenever(service.project(any()))
            .thenReturn(VehicleStateService.ProjectionResult.UPDATED)

        val projection = StateProjectionService(service)

        val envelope = StateProjectionService.TelemetryEnvelope(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            Instant.now(),
            StateProjectionService.TelemetryData(
                speedKph = BigDecimal("45"),
                battery = StateProjectionService.BatteryData(
                    BigDecimal("72")
                )
            )
        )

        assertEquals(
            VehicleStateService.ProjectionResult.UPDATED,
            projection.project(envelope)
        )

        verify(service).project(argThat {
            speedKph == BigDecimal("45") &&
                battery?.stateOfChargePercent == BigDecimal("72")
        })
    }
}