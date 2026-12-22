package com.aifleet.station

import com.aifleet.station.domain.ChargingStation
import com.aifleet.station.domain.Connector
import com.aifleet.station.domain.ConnectorStatus
import com.aifleet.station.domain.StationStatus
import com.aifleet.station.repository.ConnectorRepository
import com.aifleet.station.repository.StationRepository
import com.aifleet.station.service.StationAvailabilityService
import com.aifleet.station.service.StationService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

class StationAvailabilityServiceTest {

    private val stationRepository = mock<StationRepository>()
    private val connectorRepository = mock<ConnectorRepository>()

    private val stationService = StationService(stationRepository)

    private val service = StationAvailabilityService(
        stationService,
        connectorRepository,
    )

    @Test
    fun `only available connectors contribute capacity`() {
        val tenant = UUID.randomUUID()
        val stationId = UUID.randomUUID()

        val station = ChargingStation(
            id = stationId,
            tenantId = tenant,
            depotId = UUID.randomUUID(),
            name = "Depot Station",
            latitude = 21.1458,
            longitude = 79.0882,
            status = StationStatus.ONLINE,
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )

        val available = Connector(
            id = UUID.randomUUID(),
            tenantId = tenant,
            stationId = stationId,
            connectorNumber = 1,
            maxPowerKw = 150.0,
            status = ConnectorStatus.AVAILABLE,
            updatedAt = Instant.now(),
        )

        val occupied = Connector(
            id = UUID.randomUUID(),
            tenantId = tenant,
            stationId = stationId,
            connectorNumber = 2,
            maxPowerKw = 150.0,
            status = ConnectorStatus.OCCUPIED,
            updatedAt = Instant.now(),
        )

        whenever(
            stationRepository.findById(tenant, stationId)
        ).thenReturn(station)

        whenever(
            connectorRepository.findByStation(tenant, stationId)
        ).thenReturn(listOf(available, occupied))

        val result = service.availability(
            tenant,
            stationId,
        )

        assertThat(result.stationOnline).isTrue()
        assertThat(result.availableConnectorCount).isEqualTo(1)
        assertThat(result.availablePowerKw).isEqualTo(150.0)
    }
}