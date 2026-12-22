package com.aifleet.scheduler.domain

import java.time.Instant
import java.util.UUID

data class ChargingSchedule(
    val id: UUID,
    val tenantId: UUID,
    val vehicleId: UUID,
    val version: Long,
    val status: ScheduleStatus,
    val startAt: Instant,
    val endAt: Instant,
    val allocatedPowerKw: Double,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    init {
        require(version > 0) {
            "Schedule version must be positive"
        }
        require(endAt.isAfter(startAt)) {
            "Schedule end must be after start"
        }
        require(allocatedPowerKw >= 0) {
            "Allocated power cannot be negative"
        }
    }

    fun activate(): ChargingSchedule =
        copy(
            status = ScheduleStatus.ACTIVE,
            updatedAt = Instant.now(),
        )

    fun supersede(): ChargingSchedule =
        copy(
            status = ScheduleStatus.SUPERSEDED,
            updatedAt = Instant.now(),
        )
}