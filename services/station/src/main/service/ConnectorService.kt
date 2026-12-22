package com.aifleet.station.service

import com.aifleet.station.adapter.ChargingStationAdapter
import com.aifleet.station.domain.Connector
import com.aifleet.station.domain.ConnectorStatus
import com.aifleet.station.repository.ConnectorRepository
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class ConnectorService(
    private val repository: ConnectorRepository,
    private val adapter: ChargingStationAdapter,
) {

    fun get(
        tenantId: UUID,
        connectorId: UUID,
    ): Connector =
        repository.findById(
            tenantId,
            connectorId,
        ) ?: throw NoSuchElementException(
            "Connector $connectorId was not found"
        )

    fun updateStatus(
        tenantId: UUID,
        connectorId: UUID,
        status: ConnectorStatus,
    ): Connector {
        val current = get(tenantId, connectorId)

        val updated = current.copy(
            status = status,
            updatedAt = Instant.now(),
        )

        adapter.setConnectorStatus(
            stationId = current.stationId,
            connectorId = connectorId,
            status = status,
        )

        return repository.save(updated)
    }

    fun startCharging(
        tenantId: UUID,
        connectorId: UUID,
        powerKw: Double,
    ): Connector {
        val connector = get(tenantId, connectorId)

        check(connector.isAvailable()) {
            "Connector $connectorId is not available"
        }

        require(powerKw > 0) {
            "Charging power must be positive"
        }

        require(powerKw <= connector.maxPowerKw) {
            "Requested power exceeds connector capacity"
        }

        adapter.startCharging(
            stationId = connector.stationId,
            connectorId = connector.id,
            powerKw = powerKw,
        )

        return repository.save(
            connector.copy(
                status = ConnectorStatus.CHARGING,
                updatedAt = Instant.now(),
            )
        )
    }

    fun stopCharging(
        tenantId: UUID,
        connectorId: UUID,
    ): Connector {
        val connector = get(tenantId, connectorId)

        adapter.stopCharging(
            stationId = connector.stationId,
            connectorId = connector.id,
        )

        return repository.save(
            connector.copy(
                status = ConnectorStatus.AVAILABLE,
                updatedAt = Instant.now(),
            )
        )
    }
}