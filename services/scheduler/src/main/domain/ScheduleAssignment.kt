package com.aifleet.scheduler.domain

import java.time.Instant
import java.util.UUID

data class ScheduleAssignment(
    val id: UUID,
    val scheduleId: UUID,
    val tenantId: UUID,
    val vehicleId: UUID,
    val stationId: UUID,
    val connectorId: UUID?,
    val powerKw: Double,
    val startAt: Instant,
    val endAt: Instant,
) {
    init {
        require(powerKw >= 0) {
            "Assignment power cannot be negative"
        }
        require(endAt.isAfter(startAt)) {
            "Assignment end must be after start"
        }
    }
}