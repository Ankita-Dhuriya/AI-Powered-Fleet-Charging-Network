package com.aifleet.station.service

import com.aifleet.station.domain.ChargingStation
import com.aifleet.station.domain.StationStatus
import com.aifleet.station.dto.CreateStationRequest
import com.aifleet.station.repository.StationRepository
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class StationService(
    private val repository: StationRepository,
) {

    fun create(request: CreateStationRequest): ChargingStation {
        val now = Instant.now()

        return repository.save(
            ChargingStation(
                id = UUID.randomUUID(),
                tenantId = request.tenantId,
                depotId = request.depotId,
                name = request.name.trim(),
                latitude = request.latitude,
                longitude = request.longitude,
                status = StationStatus.ONLINE,
                createdAt = now,
                updatedAt = now,
            )
        )
    }

    fun get(
        tenantId: UUID,
        stationId: UUID,
    ): ChargingStation =
        repository.findById(
            tenantId,
            stationId,
        ) ?: throw NoSuchElementException(
            "Station $stationId was not found"
        )

    fun updateStatus(
        tenantId: UUID,
        stationId: UUID,
        status: StationStatus,
    ): ChargingStation {
        val station = get(tenantId, stationId)

        return repository.save(
            station.copy(
                status = status,
                updatedAt = Instant.now(),
            )
        )
    }
}