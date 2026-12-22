package com.aifleet.scheduler.repository

import com.aifleet.scheduler.domain.ChargingRequirement
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.util.UUID

@Repository
class CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63(
    private val jdbc: NamedParameterJdbcTemplate,
) {

    fun save(requirement: ChargingRequirement): ChargingRequirement {
        jdbc.update(
            """
            INSERT INTO charging_requirements (
                id,
                tenant_id,
                vehicle_id,
                required_energy_kwh,
                minimum_soc_percent,
                target_soc_percent,
                earliest_start,
                deadline,
                priority
            )
            VALUES (
                :id,
                :tenantId,
                :vehicleId,
                :requiredEnergy,
                :minimumSoc,
                :targetSoc,
                :earliestStart,
                :deadline,
                :priority
            )
            ON CONFLICT (id) DO UPDATE SET
                required_energy_kwh = EXCLUDED.required_energy_kwh,
                minimum_soc_percent = EXCLUDED.minimum_soc_percent,
                target_soc_percent = EXCLUDED.target_soc_percent,
                earliest_start = EXCLUDED.earliest_start,
                deadline = EXCLUDED.deadline,
                priority = EXCLUDED.priority
            """.trimIndent(),
            mapOf(
                "id" to requirement.id,
                "tenantId" to requirement.tenantId,
                "vehicleId" to requirement.vehicleId,
                "requiredEnergy" to requirement.requiredEnergyKwh,
                "minimumSoc" to requirement.minimumSocPercent,
                "targetSoc" to requirement.targetSocPercent,
                "earliestStart" to Timestamp.from(requirement.earliestStart),
                "deadline" to Timestamp.from(requirement.deadline),
                "priority" to requirement.priority,
            ),
        )

        return requirement
    }

    fun findById(
        tenantId: UUID,
        id: UUID,
    ): ChargingRequirement? =
        jdbc.query(
            """
            SELECT *
            FROM charging_requirements
            WHERE id = :id
              AND tenant_id = :tenantId
            """.trimIndent(),
            mapOf(
                "id" to id,
                "tenantId" to tenantId,
            ),
        ) { rs, _ ->
            ChargingRequirement(
                id = rs.getObject("id", UUID::class.java),
                tenantId = rs.getObject("tenant_id", UUID::class.java),
                vehicleId = rs.getObject("vehicle_id", UUID::class.java),
                requiredEnergyKwh = rs.getDouble("required_energy_kwh"),
                minimumSocPercent = rs.getDouble("minimum_soc_percent"),
                targetSocPercent = rs.getDouble("target_soc_percent"),
                earliestStart = rs.getTimestamp("earliest_start").toInstant(),
                deadline = rs.getTimestamp("deadline").toInstant(),
                priority = rs.getInt("priority"),
            )
        }
        .firstOrNull()
}