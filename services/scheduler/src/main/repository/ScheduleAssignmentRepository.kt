package com.aifleet.scheduler.repository

import com.aifleet.scheduler.domain.ScheduleAssignment
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp

@Repository
class ScheduleAssignmentRepository(
    private val jdbc: NamedParameterJdbcTemplate,
) {

    fun save(assignment: ScheduleAssignment): ScheduleAssignment {
        jdbc.update(
            """
            INSERT INTO schedule_assignments (
                id,
                schedule_id,
                tenant_id,
                vehicle_id,
                station_id,
                connector_id,
                power_kw,
                start_at,
                end_at
            )
            VALUES (
                :id,
                :scheduleId,
                :tenantId,
                :vehicleId,
                :stationId,
                :connectorId,
                :power,
                :startAt,
                :endAt
            )
            ON CONFLICT (id) DO UPDATE SET
                station_id = EXCLUDED.station_id,
                connector_id = EXCLUDED.connector_id,
                power_kw = EXCLUDED.power_kw,
                start_at = EXCLUDED.start_at,
                end_at = EXCLUDED.end_at
            """.trimIndent(),
            mapOf(
                "id" to assignment.id,
                "scheduleId" to assignment.scheduleId,
                "tenantId" to assignment.tenantId,
                "vehicleId" to assignment.vehicleId,
                "stationId" to assignment.stationId,
                "connectorId" to assignment.connectorId,
                "power" to assignment.powerKw,
                "startAt" to Timestamp.from(assignment.startAt),
                "endAt" to Timestamp.from(assignment.endAt),
            ),
        )

        return assignment
    }

    fun deleteForSchedule(
        tenantId: java.util.UUID,
        scheduleId: java.util.UUID,
    ) {
        jdbc.update(
            """
            DELETE FROM schedule_assignments
            WHERE tenant_id = :tenantId
              AND schedule_id = :scheduleId
            """.trimIndent(),
            mapOf(
                "tenantId" to tenantId,
                "scheduleId" to scheduleId,
            ),
        )
    }
}