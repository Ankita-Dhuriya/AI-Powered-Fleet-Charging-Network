package com.aifleet.station.dto

import com.aifleet.station.domain.ChargingStation
import com.aifleet.station.domain.StationStatus
import java.time.Instant
import java.util.UUID

data class StationResponse(
    val id: UUID,
    val tenantId: UUID,
    val depotId: UUID,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val status: StationStatus,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(station: ChargingStation) =
            StationResponse(
                id = station.id,
                tenantId = station.tenantId,
                depotId = station.depotId,
                name = station.name,
                latitude = station.latitude,
                longitude = station.longitude,
                status = station.status,
                createdAt = station.createdAt,
                updatedAt = station.updatedAt,
            )
    }
}