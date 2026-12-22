// TODO: Generate the complete implementation for this source file.

package com.aifleet.state

import com.aifleet.state.consumer.TelemetryConsumer
import com.aifleet.state.service.StateProjectionService
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import kotlin.test.assertNotNull

class TelemetryConsumerTest {

    @Test
    fun `consumer parses telemetry envelope and projects it`() {
        val projection = mock<StateProjectionService>()
        val consumer = TelemetryConsumer(jacksonObjectMapper(), projection)

        val event = """
            {
              "eventId": "11111111-1111-1111-1111-111111111111",
              "tenantId": "22222222-2222-2222-2222-222222222222",
              "occurredAt": "2026-01-01T00:00:00Z",
              "aggregate": {
                "type": "vehicle",
                "id": "33333333-3333-3333-3333-333333333333"
              },
              "data": {
                "speedKph": 30,
                "battery": {
                  "stateOfChargePercent": 80
                }
              }
            }
        """.trimIndent()

        consumer.consume(event)

        verify(projection).project(argThat {
            vehicleId.toString() == "33333333-3333-3333-3333-333333333333"
        })
    }

    @Test
    fun `malformed event fails instead of being silently acknowledged`() {
        val consumer = TelemetryConsumer(
            jacksonObjectMapper(),
            mock()
        )

        org.junit.jupiter.api.assertThrows<Exception> {
            consumer.consume("{invalid-json")
        }

        assertNotNull(consumer)
    }
}