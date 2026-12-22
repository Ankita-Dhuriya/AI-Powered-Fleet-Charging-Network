package com.aifleet.station.repository

import com.aifleet.station.domain.ChargingStation
import com.aifleet.station.domain.StationStatus
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.util.UUID

@Repository
class StationRepository(
    private val jdbc: NamedParameterJdbcTemplate,
) {

    fun save(station: ChargingStation): ChargingStation {
        jdbc.update(
            """
            INSERT INTO stations (
                id,
                tenant_id,
                depot_id,
                name,
                latitude,
                longitude,
                status,
                created_at,
                updated_at
            )
            VALUES (
                :id,
                :tenantId,
                :depotId,
                :name,
                :latitude,
                :longitude,
                :status,
                :createdAt,
                :updatedAt
            )
            ON CONFLICT (id) DO UPDATE SET
                name = EXCLUDED.name,
                latitude = EXCLUDED.latitude,
                longitude = EXCLUDED.longitude,
                status = EXCLUDED.status,
                updated_at = EXCLUDED.updated_at
            """.trimIndent(),
            mapOf(
                "id" to station.id,
                "tenantId" to station.tenantId,
                "depotId" to station.depotId,
                "name" to station.name,
                "latitude" to station.latitude,
                "longitude" to station.longitude,
                "status" to station.status.name,
                "createdAt" to Timestamp.from(station.createdAt),
                "updatedAt" to Timestamp.from(station.updatedAt),
            ),
        )

        return station
    }

    fun findById(
        tenantId: UUID,
        id: UUID,
    ): ChargingStation? =
        jdbc.query(
            """
            SELECT *
            FROM stations
            WHERE id = :id
              AND tenant_id = :tenantId
            """.trimIndent(),
            mapOf(
                "id" to id,
                "tenantId" to tenantId,
            ),
        ) { rs, _ ->
            ChargingStation(
                id = rs.getObject("id", UUID::class.java),
                tenantId = rs.getObject("tenant_id", UUID::class.java),
                depotId = rs.getObject("depot_id", UUID::class.java),
                name = rs.getString("name"),
                latitude = rs.getDouble("latitude"),
                longitude = rs.getDouble("longitude"),
                status = StationStatus.valueOf(
                    rs.getString("status")
                ),
                createdAt = rs.getTimestamp("created_at").toInstant(),
                updatedAt = rs.getTimestamp("updated_at").toInstant(),
            )
        }
        .firstOrNull()
}