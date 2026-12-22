package com.aifleet.station.adapter

import com.aifleet.station.domain.Connector
import com.aifleet.station.domain.ConnectorStatus
import java.util.UUID

interface ChargingStationAdapter {

    fun getConnectorStatus(
        stationId: UUID,
        connectorId: UUID,
    ): ConnectorStatus

    fun setConnectorStatus(
        stationId: UUID,
        connectorId: UUID,
        status: ConnectorStatus,
    ): Connector

    fun startCharging(
        stationId: UUID,
        connectorId: UUID,
        powerKw: Double,
    )

    fun stopCharging(
        stationId: UUID,
        connectorId: UUID,
    )
}