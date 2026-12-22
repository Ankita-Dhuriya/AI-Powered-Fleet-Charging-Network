package com.aifleet.station

import com.aifleet.station.domain.ChargingStation
import com.aifleet.station.repository.StationRepository
import com.aifleet.station.service.StationService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.util.UUID

class StationServiceTest {

    private val repository = mock<StationRepository>()
    private val service = StationService(repository)

    @Test
    fun `create station persists station`() {
        whenever(repository.save(any<ChargingStation>()))
            .thenAnswer { it.arguments[0] }

        val request = com.aifleet.station.dto.CreateStationRequest(
            tenantId = UUID.randomUUID(),
            depotId = UUID.randomUUID(),
            name = "Depot Fast Charger",
            latitude = 21.1458,
            longitude = 79.0882,
        )

        val result = service.create(request)

        assertThat(result.name).isEqualTo("Depot Fast Charger")
        assertThat(result.status)
            .isEqualTo(com.aifleet.station.domain.StationStatus.ONLINE)
    }
}