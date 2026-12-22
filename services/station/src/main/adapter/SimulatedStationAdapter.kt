package com.aifleet.station.adapter

import com.aifleet.station.domain.Connector
import com.aifleet.station.domain.ConnectorStatus
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Component
class SimulatedStationAdapter : ChargingStationAdapter {

    private val statuses = ConcurrentHashMap<UUID, ConnectorStatus>()

    override fun getConnectorStatus(
        stationId: UUID,
        connectorId: UUID,
    ): ConnectorStatus =
        statuses[connectorId] ?: ConnectorStatus.AVAILABLE

    override fun setConnectorStatus(
        stationId: UUID,
        connectorId: UUID,
        status: ConnectorStatus,
    ): Connector {
        statuses[connectorId] = status

        return Connector(
            id = connectorId,
            tenantId = UUID(0, 0),
            stationId = stationId,
            connectorNumber = 1,
            maxPowerKw = 150.0,
            status = status,
            updatedAt = Instant.now(),
        )
    }

    override fun startCharging(
        stationId: UUID,
        connectorId: UUID,
        powerKw: Double,
    ) {
        require(powerKw > 0) {
            "Charging power must be positive"
        }

        val current = getConnectorStatus(
            stationId,
            connectorId,
        )

        check(
            current == ConnectorStatus.AVAILABLE ||
                current == ConnectorStatus.RESERVED
        ) {
            "Connector $connectorId is not available"
        }

        statuses[connectorId] = ConnectorStatus.CHARGING
    }

    override fun stopCharging(
        stationId: UUID,
        connectorId: UUID,
    ) {
        statuses[connectorId] = ConnectorStatus.AVAILABLE
    }
}