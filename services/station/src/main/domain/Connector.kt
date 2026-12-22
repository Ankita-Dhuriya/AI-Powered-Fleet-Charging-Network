package com.aifleet.station.domain

import java.time.Instant
import java.util.UUID

data class Connector(
    val id: UUID,
    val tenantId: UUID,
    val stationId: UUID,
    val connectorNumber: Int,
    val maxPowerKw: Double,
    val status: ConnectorStatus,
    val updatedAt: Instant,
) {
    init {
        require(connectorNumber > 0) {
            "connectorNumber must be positive"
        }
        require(maxPowerKw > 0) {
            "maxPowerKw must be positive"
        }
    }

    fun isAvailable(): Boolean =
        status == ConnectorStatus.AVAILABLE
}