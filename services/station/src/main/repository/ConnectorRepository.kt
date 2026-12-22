package com.aifleet.station.repository

import com.aifleet.station.domain.Connector
import com.aifleet.station.domain.ConnectorStatus
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.util.UUID

@Repository
class ConnectorRepository(
    private val jdbc: NamedParameterJdbcTemplate,
) {

    fun save(connector: Connector): Connector {
        jdbc.update(
            """
            INSERT INTO connectors (
                id,
                tenant_id,
                station_id,
                connector_number,
                max_power_kw,
                status,
                updated_at
            )
            VALUES (
                :id,
                :tenantId,
                :stationId,
                :number,
                :power,
                :status,
                :updatedAt
            )
            ON CONFLICT (id) DO UPDATE SET
                max_power_kw = EXCLUDED.max_power_kw,
                status = EXCLUDED.status,
                updated_at = EXCLUDED.updated_at
            """.trimIndent(),
            mapOf(
                "id" to connector.id,
                "tenantId" to connector.tenantId,
                "stationId" to connector.stationId,
                "number" to connector.connectorNumber,
                "power" to connector.maxPowerKw,
                "status" to connector.status.name,
                "updatedAt" to Timestamp.from(connector.updatedAt),
            ),
        )

        return connector
    }

    fun findById(
        tenantId: UUID,
        id: UUID,
    ): Connector? =
        jdbc.query(
            """
            SELECT *
            FROM connectors
            WHERE id = :id
              AND tenant_id = :tenantId
            """.trimIndent(),
            mapOf(
                "id" to id,
                "tenantId" to tenantId,
            ),
        ) { rs, _ ->
            Connector(
                id = rs.getObject("id", UUID::class.java),
                tenantId = rs.getObject("tenant_id", UUID::class.java),
                stationId = rs.getObject("station_id", UUID::class.java),
                connectorNumber = rs.getInt("connector_number"),
                maxPowerKw = rs.getDouble("max_power_kw"),
                status = ConnectorStatus.valueOf(
                    rs.getString("status")
                ),
                updatedAt = rs.getTimestamp("updated_at").toInstant(),
            )
        }
        .firstOrNull()

    fun findByStation(
        tenantId: UUID,
        stationId: UUID,
    ): List<Connector> =
        jdbc.query(
            """
            SELECT *
            FROM connectors
            WHERE tenant_id = :tenantId
              AND station_id = :stationId
            ORDER BY connector_number
            """.trimIndent(),
            mapOf(
                "tenantId" to tenantId,
                "stationId" to stationId,
            ),
        ) { rs, _ ->
            Connector(
                id = rs.getObject("id", UUID::class.java),
                tenantId = rs.getObject("tenant_id", UUID::class.java),
                stationId = rs.getObject("station_id", UUID::class.java),
                connectorNumber = rs.getInt("connector_number"),
                maxPowerKw = rs.getDouble("max_power_kw"),
                status = ConnectorStatus.valueOf(
                    rs.getString("status")
                ),
                updatedAt = rs.getTimestamp("updated_at").toInstant(),
            )
        }
}