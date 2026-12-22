package com.aifleet.analytics.repository

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Repository
class AnalyticsRepository(
    private val jdbc: NamedParameterJdbcTemplate
) {
    fun fleetSummary(tenantId: UUID, fleetId: UUID): FleetSummary {
        val sql = """
            SELECT
                COUNT(*) AS vehicle_count,
                COUNT(*) FILTER (
                    WHERE v.status = 'ACTIVE'
                ) AS active_vehicle_count
            FROM vehicles v
            WHERE v.tenant_id = :tenantId
              AND v.fleet_id = :fleetId
        """.trimIndent()

        return jdbc.queryForObject(
            sql,
            MapSqlParameterSource()
                .addValue("tenantId", tenantId)
                .addValue("fleetId", fleetId)
        ) { rs, _ ->
            FleetSummary(
                vehicleCount = rs.getLong("vehicle_count"),
                activeVehicleCount = rs.getLong("active_vehicle_count")
            )
        } ?: FleetSummary(0, 0)
    }

    fun energy(
        tenantId: UUID,
        from: Instant,
        to: Instant
    ): EnergySummary {
        val sql = """
            SELECT
                COALESCE(SUM(energy_delivered_kwh), 0) AS energy_kwh,
                COUNT(*) AS sessions
            FROM charging_sessions
            WHERE tenant_id = :tenantId
              AND started_at >= :from
              AND started_at < :to
        """.trimIndent()

        return jdbc.queryForObject(
            sql,
            MapSqlParameterSource()
                .addValue("tenantId", tenantId)
                .addValue("from", from)
                .addValue("to", to)
        ) { rs, _ ->
            EnergySummary(
                energyKwh = rs.getBigDecimal("energy_kwh"),
                chargingSessions = rs.getLong("sessions")
            )
        } ?: EnergySummary(BigDecimal.ZERO, 0)
    }

    fun chargingCost(
        tenantId: UUID,
        from: Instant,
        to: Instant
    ): CostSummary {
        val sql = """
            SELECT
                COALESCE(SUM(cs.energy_delivered_kwh * ep.price_per_kwh), 0)
                    AS total_cost
            FROM charging_sessions cs
            LEFT JOIN electricity_prices ep
              ON ep.tenant_id = cs.tenant_id
             AND cs.started_at >= ep.effective_from
             AND cs.started_at < ep.effective_to
            WHERE cs.tenant_id = :tenantId
              AND cs.started_at >= :from
              AND cs.started_at < :to
        """.trimIndent()

        return jdbc.queryForObject(
            sql,
            MapSqlParameterSource()
                .addValue("tenantId", tenantId)
                .addValue("from", from)
                .addValue("to", to)
        ) { rs, _ ->
            CostSummary(rs.getBigDecimal("total_cost"))
        } ?: CostSummary(BigDecimal.ZERO)
    }

    fun depotSummary(
        tenantId: UUID,
        depotId: UUID
    ): DepotSummary {
        val sql = """
            SELECT
                COUNT(DISTINCT s.id) AS station_count,
                COUNT(c.id) AS connector_count,
                COALESCE(SUM(c.max_power_kw), 0) AS installed_power_kw
            FROM stations s
            LEFT JOIN connectors c ON c.station_id = s.id
            WHERE s.tenant_id = :tenantId
              AND s.depot_id = :depotId
        """.trimIndent()

        return jdbc.queryForObject(
            sql,
            MapSqlParameterSource()
                .addValue("tenantId", tenantId)
                .addValue("depotId", depotId)
        ) { rs, _ ->
            DepotSummary(
                stationCount = rs.getLong("station_count"),
                connectorCount = rs.getLong("connector_count"),
                installedPowerKw = rs.getBigDecimal("installed_power_kw")
            )
        } ?: DepotSummary(0, 0, BigDecimal.ZERO)
    }

    data class FleetSummary(
        val vehicleCount: Long,
        val activeVehicleCount: Long
    )

    data class EnergySummary(
        val energyKwh: BigDecimal,
        val chargingSessions: Long
    )

    data class CostSummary(
        val totalCost: BigDecimal
    )

    data class DepotSummary(
        val stationCount: Long,
        val connectorCount: Long,
        val installedPowerKw: BigDecimal
    )
}