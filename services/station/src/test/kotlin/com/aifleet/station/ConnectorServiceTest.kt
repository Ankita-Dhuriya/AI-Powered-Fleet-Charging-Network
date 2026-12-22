package com.aifleet.station

import com.aifleet.station.adapter.ChargingStationAdapter
import com.aifleet.station.domain.Connector
import com.aifleet.station.domain.ConnectorStatus
import com.aifleet.station.repository.ConnectorRepository
import com.aifleet.station.service.ConnectorService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.time.Instant
import java.util.UUID

class ConnectorServiceTest {

    private val repository = mock<ConnectorRepository>()
    private val adapter = mock<ChargingStationAdapter>()
    private val service = ConnectorService(repository, adapter)

    @Test
    fun `start charging transitions available connector`() {
        val tenant = UUID.randomUUID()
        val connector = Connector(
            id = UUID.randomUUID(),
            tenantId = tenant,
            stationId = UUID.randomUUID(),
            connectorNumber = 1,
            maxPowerKw = 150.0,
            status = ConnectorStatus.AVAILABLE,
            updatedAt = Instant.now(),
        )

        whenever(
            repository.findById(tenant, connector.id)
        ).thenReturn(connector)

        whenever(
            repository.save(any<Connector>())
        ).thenAnswer { it.arguments[0] }

        val result = service.startCharging(
            tenantId = tenant,
            connectorId = connector.id,
            powerKw = 100.0,
        )

        assertThat(result.status)
            .isEqualTo(ConnectorStatus.CHARGING)

        verify(adapter).startCharging(
            connector.stationId,
            connector.id,
            100.0,
        )
    }
}