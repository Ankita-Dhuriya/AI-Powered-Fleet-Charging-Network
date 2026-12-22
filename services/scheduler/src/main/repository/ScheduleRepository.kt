package com.aifleet.scheduler.repository

import com.aifleet.scheduler.domain.ChargingSchedule
import com.aifleet.scheduler.domain.ScheduleStatus
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.util.UUID

@Repository
class ScheduleRepository(
    private val jdbc: NamedParameterJdbcTemplate,
) {

    fun save(schedule: ChargingSchedule): ChargingSchedule {
        jdbc.update(
            """
            INSERT INTO schedules (
                id,
                tenant_id,
                vehicle_id,
                version,
                status,
                start_at,
                end_at,
                allocated_power_kw,
                created_at,
                updated_at
            )
            VALUES (
                :id,
                :tenantId,
                :vehicleId,
                :version,
                :status,
                :startAt,
                :endAt,
                :power,
                :createdAt,
                :updatedAt
            )
            ON CONFLICT (id) DO UPDATE SET
                version = EXCLUDED.version,
                status = EXCLUDED.status,
                start_at = EXCLUDED.start_at,
                end_at = EXCLUDED.end_at,
                allocated_power_kw = EXCLUDED.allocated_power_kw,
                updated_at = EXCLUDED.updated_at
            """.trimIndent(),
            mapOf(
                "id" to schedule.id,
                "tenantId" to schedule.tenantId,
                "vehicleId" to schedule.vehicleId,
                "version" to schedule.version,
                "status" to schedule.status.name,
                "startAt" to Timestamp.from(schedule.startAt),
                "endAt" to Timestamp.from(schedule.endAt),
                "power" to schedule.allocatedPowerKw,
                "createdAt" to Timestamp.from(schedule.createdAt),
                "updatedAt" to Timestamp.from(schedule.updatedAt),
            ),
        )

        return schedule
    }

    fun findById(
        tenantId: UUID,
        id: UUID,
    ): ChargingSchedule? =
        jdbc.query(
            """
            SELECT *
            FROM schedules
            WHERE id = :id
              AND tenant_id = :tenantId
            """.trimIndent(),
            mapOf("id" to id, "tenantId" to tenantId),
        ) { rs, _ ->
            ChargingSchedule(
                id = rs.getObject("id", UUID::class.java),
                tenantId = rs.getObject("tenant_id", UUID::class.java),
                vehicleId = rs.getObject("vehicle_id", UUID::class.java),
                version = rs.getLong("version"),
                status = ScheduleStatus.valueOf(rs.getString("status")),
                startAt = rs.getTimestamp("start_at").toInstant(),
                endAt = rs.getTimestamp("end_at").toInstant(),
                allocatedPowerKw = rs.getDouble("allocated_power_kw"),
                createdAt = rs.getTimestamp("created_at").toInstant(),
                updatedAt = rs.getTimestamp("updated_at").toInstant(),
            )
        }
        .firstOrNull()

    fun findActiveByVehicle(
        tenantId: UUID,
        vehicleId: UUID,
    ): ChargingSchedule? =
        jdbc.query(
            """
            SELECT *
            FROM schedules
            WHERE tenant_id = :tenantId
              AND vehicle_id = :vehicleId
              AND status = 'ACTIVE'
            ORDER BY version DESC
            LIMIT 1
            """.trimIndent(),
            mapOf(
                "tenantId" to tenantId,
                "vehicleId" to vehicleId,
            ),
        ) { rs, _ ->
            ChargingSchedule(
                id = rs.getObject("id", UUID::class.java),
                tenantId = rs.getObject("tenant_id", UUID::class.java),
                vehicleId = rs.getObject("vehicle_id", UUID::class.java),
                version = rs.getLong("version"),
                status = ScheduleStatus.valueOf(rs.getString("status")),
                startAt = rs.getTimestamp("start_at").toInstant(),
                endAt = rs.getTimestamp("end_at").toInstant(),
                allocatedPowerKw = rs.getDouble("allocated_power_kw"),
                createdAt = rs.getTimestamp("created_at").toInstant(),
                updatedAt = rs.getTimestamp("updated_at").toInstant(),
            )
        }
        .firstOrNull()
}