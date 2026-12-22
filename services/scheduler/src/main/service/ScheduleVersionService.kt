package com.aifleet.scheduler.service

import com.aifleet.scheduler.domain.ChargingSchedule
import com.aifleet.scheduler.repository.ScheduleRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ScheduleVersionService(
    private val scheduleRepository: ScheduleRepository,
) {

    fun nextVersion(
        tenantId: UUID,
        vehicleId: UUID,
    ): Long {
        val current = scheduleRepository.findActiveByVehicle(
            tenantId = tenantId,
            vehicleId = vehicleId,
        )

        return (current?.version ?: 0L) + 1L
    }

    fun requireNewerVersion(
        existing: ChargingSchedule?,
        candidateVersion: Long,
    ) {
        if (candidateVersion <= 0) {
            throw IllegalArgumentException(
                "Schedule version must be positive"
            )
        }

        if (existing != null && candidateVersion <= existing.version) {
            throw IllegalStateException(
                "Candidate schedule version $candidateVersion is not newer than " +
                    "existing version ${existing.version}"
            )
        }
    }
}