package com.aifleet.station.dto

import com.aifleet.station.domain.Connector
import com.aifleet.station.domain.ConnectorStatus
import java.time.Instant
import java.util.UUID

data class ConnectorResponse(
    val id: UUID,
    val stationId: UUID,
    val connectorNumber: Int,
    val maxPowerKw: Double,
    val status: ConnectorStatus,
    val updatedAt: Instant,
) {
    companion object {
        fun from(connector: Connector) =
            ConnectorResponse(
                id = connector.id,
                stationId = connector.stationId,
                connectorNumber = connector.connectorNumber,
                maxPowerKw = connector.maxPowerKw,
                status = connector.status,
                updatedAt = connector.updatedAt,
            )
    }
}