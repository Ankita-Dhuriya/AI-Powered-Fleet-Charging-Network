package com.aifleet.station.service

import com.aifleet.station.domain.ConnectorStatus
import com.aifleet.station.domain.StationStatus
import com.aifleet.station.repository.ConnectorRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class StationAvailabilityService(
    private val stationService: StationService,
    private val connectorRepository: ConnectorRepository,
) {

    fun availability(
        tenantId: UUID,
        stationId: UUID,
    ): StationAvailability {
        val station = stationService.get(
            tenantId,
            stationId,
        )

        val connectors = connectorRepository.findByStation(
            tenantId,
            stationId,
        )

        val available = if (
            station.status == StationStatus.ONLINE
        ) {
            connectors.filter {
                it.status == ConnectorStatus.AVAILABLE
            }
        } else {
            emptyList()
        }

        return StationAvailability(
            stationId = station.id,
            stationOnline = station.status == StationStatus.ONLINE,
            availableConnectorCount = available.size,
            availablePowerKw = available.sumOf { it.maxPowerKw },
        )
    }
}

data class StationAvailability(
    val stationId: UUID,
    val stationOnline: Boolean,
    val availableConnectorCount: Int,
    val availablePowerKw: Double,
)