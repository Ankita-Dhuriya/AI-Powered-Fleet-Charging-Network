package com.aifleet.station.domain

import java.time.Instant
import java.util.UUID

data class ChargingStation(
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
    init {
        require(name.isNotBlank()) {
            "Station name must not be blank"
        }
        require(latitude in -90.0..90.0) {
            "Invalid latitude"
        }
        require(longitude in -180.0..180.0) {
            "Invalid longitude"
        }
    }

    fun isOperational(): Boolean =
        status == StationStatus.ONLINE
}